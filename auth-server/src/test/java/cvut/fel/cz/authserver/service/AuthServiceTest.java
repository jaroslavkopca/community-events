package cvut.fel.cz.authserver.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.contains;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.authserver.utils.CookieUtil;
import cvut.fel.cz.authserver.utils.CoreAuthClient;
import cvut.fel.cz.authserver.utils.TokenBlacklist;
import cz.cvut.fel.infrastructure.dto.kafka.message.UpdateMessage;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.util.ReflectionTestUtils;

class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock private JwtDecoder jwtDecoder;
    @Mock private TokenBlacklist tokenBlacklist;
    @Mock private CoreAuthClient coreAuthClient;
    @Mock private TokenService tokenService;
    @Mock private SecureKafkaTemplate kafkaTemplate;

    @Mock private HttpServletRequest httpRequest;
    @Mock private HttpServletResponse httpResponse;

    private AuthenticatedUserDTO mockUser;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(authService, "secureKafkaTemplate", kafkaTemplate);

        mockUser = new AuthenticatedUserDTO(1L, "tester",
                java.util.List.of("USER"), "ONLINE");
    }

    @Test
    void login_shouldReturnTokenResponse_whenValid() {
        LoginRequestDTO request = new LoginRequestDTO("tester", "password");
        TokenResponseDTO expected = new TokenResponseDTO("access", "Bearer", 0);

        when(coreAuthClient.authenticateUser(request)).thenReturn(mockUser);
        when(coreAuthClient.getUserPrincipal(1L)).thenReturn(mockUser);
        when(tokenService.createAccessToken(mockUser)).thenReturn("access");
        when(tokenService.createRefreshToken(1L)).thenReturn("refresh");
        when(tokenService.createTokenResponse("access")).thenReturn(expected);

        TokenResponseDTO result = authService.login(request, httpResponse);

        assertThat(result.getAccess_token()).isEqualTo("access");
        verify(tokenService).setRefreshTokenCookie(httpResponse, "refresh");
    }

    @Test
    void refresh_shouldRotateRefreshToken_whenValid() {
        String refreshToken = "refresh-token";
        Jwt jwt = mock(Jwt.class);

        try (MockedStatic<CookieUtil> cookieUtilMock = mockStatic(CookieUtil.class)) {
            cookieUtilMock.when(() -> CookieUtil.extractCookie(httpRequest, "refresh_token"))
                    .thenReturn(refreshToken);

            when(tokenBlacklist.isBlacklisted(refreshToken)).thenReturn(false);
            when(jwtDecoder.decode(refreshToken)).thenReturn(jwt);
            when(jwt.getClaimAsString("type")).thenReturn("refresh_token");
            when(jwt.getClaim("userId")).thenReturn(1L);

            when(coreAuthClient.getUserPrincipal(1L)).thenReturn(mockUser);
            when(tokenService.createAccessToken(mockUser)).thenReturn("access");
            when(tokenService.createRefreshToken(1L)).thenReturn("rotated");
            when(tokenService.createTokenResponse("access")).thenReturn(new TokenResponseDTO("access", "Bearer", 0));

            TokenResponseDTO result = authService.refresh(httpRequest, httpResponse);

            assertThat(result.getAccess_token()).isEqualTo("access");
            verify(tokenService).setRefreshTokenCookie(httpResponse, "rotated");
        }
    }


    @Test
    void refresh_shouldThrow_whenMissingCookie() {
        when(CookieUtil.extractCookie(httpRequest, "refresh_token")).thenReturn(null);

        assertThatThrownBy(() -> authService.refresh(httpRequest, httpResponse))
                .isInstanceOf(ServiceHttpException.class)
                .hasMessageContaining("Missing refresh token");
    }

    @Test
    void refresh_shouldThrow_whenTokenBlacklisted() {
        Cookie[] cookies = { new Cookie("refresh_token", "refresh") };
        when(httpRequest.getCookies()).thenReturn(cookies);
        when(tokenBlacklist.isBlacklisted("refresh")).thenReturn(true);

        assertThatThrownBy(() -> authService.refresh(httpRequest, httpResponse))
                .isInstanceOf(ServiceHttpException.class)
                .hasMessageContaining("blacklisted");
    }

    @Test
    void logout_shouldBlacklistTokenAndClearCookie() {
        String refreshToken = "refresh";
        Jwt jwt = mock(Jwt.class);
        Instant expiresAt = Instant.now().plusSeconds(3600);

        Cookie[] cookies = new Cookie[] {
                new Cookie("refresh_token", refreshToken)
        };

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(1L);

            when(httpRequest.getCookies()).thenReturn(cookies);
            when(jwtDecoder.decode(refreshToken)).thenReturn(jwt);
            when(jwt.getExpiresAt()).thenReturn(expiresAt);

            authService.logout(httpRequest, httpResponse);

            verify(tokenBlacklist).blacklist(refreshToken, expiresAt);
            verify(coreAuthClient).logoutUser(1L);
            verify(httpResponse).setHeader(eq("Set-Cookie"), contains("Max-Age=0"));
        }
    }

    @Test
    void generateAccessToken_shouldSendKafkaUpdate() {
        when(coreAuthClient.getUserPrincipal(1L)).thenReturn(mockUser);
        when(tokenService.createAccessToken(mockUser)).thenReturn("access");

        authService.generateAccessToken(1L);

        verify(kafkaTemplate).send(eq("community-events.client-updates"),
                argThat(msg -> msg instanceof UpdateMessage &&
                        ((UpdateMessage) msg).topic().equals("user/token/1") &&
                        ((Map<?, ?>)((UpdateMessage) msg).payload()).get("token").equals("access")));
    }

    @Test
    void register_shouldCallCoreAuthClient() {
        RegisterUserRequestDTO req = new RegisterUserRequestDTO("email", "username", "pass", "f", "l");
        UserDTO userDTO = new UserDTO();
        when(coreAuthClient.registerUser(req)).thenReturn(userDTO);

        UserDTO result = authService.register(req);

        assertThat(result).isNotNull();
    }

}
