//package cvut.fel.cz.authserver.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//
//import cvut.fel.cz.authserver.config.JwtProperties;
//import cvut.fel.cz.authserver.utils.CoreAuthClient;
//import cvut.fel.cz.authserver.utils.TokenBlacklist;
//import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
//import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
//import jakarta.servlet.http.Cookie;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.util.List;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.security.oauth2.jwt.JwtDecoder;
//import org.springframework.security.oauth2.jwt.JwtEncoder;
//import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
//import org.springframework.test.util.ReflectionTestUtils;
//
//@ExtendWith(MockitoExtension.class)
//class AuthServiceTest {
//
//    @Mock
//    private JwtEncoder jwtEncoder;
//    @Mock private JwtDecoder jwtDecoder;
//    @Mock private TokenBlacklist tokenBlacklist;
//    @Mock private CoreAuthClient coreAuthClient;
//    @Mock private HttpServletResponse httpServletResponse;
//    @Mock private HttpServletRequest httpServletRequest;
//
//    @InjectMocks
//    private AuthService authService;
//
//    @Mock private Jwt accessJwt;
//    @Mock private Jwt refreshJwt;
//
//    @BeforeEach
//    void setUp() {
//        JwtProperties props = new JwtProperties();
//        props.setIssuer("test-issuer");
//        props.setAccessTokenExpirationMinutes(10);
//        props.setRefreshTokenExpirationDays(1);
//        ReflectionTestUtils.setField(authService, "jwtProperties", props);
//    }
//
//    @Test
//    void login_returnsTokenResponseDTO() {
//        LoginRequestDTO login = new LoginRequestDTO("user", "pass");
//        List<String> roles = List.of("USER");
//
//        when(coreAuthClient.authenticateAndFetchRoles(login)).thenReturn(roles);
//
//        when(accessJwt.getTokenValue()).thenReturn("access-token");
//        when(refreshJwt.getTokenValue()).thenReturn("refresh-token");
//
//        // First call returns access token, second returns refresh token
//        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
//                .thenReturn(accessJwt)
//                .thenReturn(refreshJwt);
//
//        TokenResponseDTO result = authService.login(login, httpServletResponse);
//
//        assertEquals("access-token", result.getAccess_token());
//        assertEquals("Bearer", result.getToken_type());
//        assertEquals(600, result.getExpires_in());
//        assertEquals(List.of("USER"), result.getRoles());
//    }
//
//    @Test
//    void refresh_returnsNewAccessToken() {
//        String refreshToken = "refresh-token";
//        String username = "user";
//
//        // Simulate valid cookie
//        when(httpServletRequest.getCookies()).thenReturn(new Cookie[] {
//                new Cookie("refresh_token", refreshToken)
//        });
//
//        Jwt decodedJwt = org.mockito.Mockito.mock(Jwt.class);
//        when(decodedJwt.getClaimAsString("type")).thenReturn("refresh_token");
//        when(decodedJwt.getSubject()).thenReturn(username);
//        when(jwtDecoder.decode(refreshToken)).thenReturn(decodedJwt);
//
//        when(tokenBlacklist.isBlacklisted(refreshToken)).thenReturn(false);
//
//        Jwt newAccessJwt = org.mockito.Mockito.mock(Jwt.class);
//        Jwt newRefreshJwt = org.mockito.Mockito.mock(Jwt.class);
//        when(newAccessJwt.getTokenValue()).thenReturn("new-access-token");
//        when(newRefreshJwt.getTokenValue()).thenReturn("new-refresh-token");
//
//        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
//                .thenReturn(newAccessJwt)
//                .thenReturn(newRefreshJwt);
//
//        TokenResponseDTO result = authService.refresh(httpServletRequest, httpServletResponse);
//
//        assertEquals("new-access-token", result.getAccess_token());
//        assertEquals("Bearer", result.getToken_type());
//        assertEquals(600, result.getExpires_in()); // 10 min * 60 sec
//        assertEquals(List.of(), result.getRoles()); // empty by default
//    }
//
//    @Test
//    void refresh_throwsWhenTokenBlacklisted() {
//        String refreshToken = "blacklisted-token";
//
//        when(httpServletRequest.getCookies()).thenReturn(new Cookie[] {
//                new Cookie("refresh_token", refreshToken)
//        });
//        when(tokenBlacklist.isBlacklisted(refreshToken)).thenReturn(true);
//
//        IllegalArgumentException ex = org.junit.jupiter.api.Assertions.assertThrows(
//                IllegalArgumentException.class,
//                () -> authService.refresh(httpServletRequest, httpServletResponse)
//        );
//
//        assertEquals("Token is blacklisted", ex.getMessage());
//    }
//
//}
