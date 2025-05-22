package cvut.fel.cz.authserver.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.authserver.config.JwtProperties;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

class TokenServiceTest {

    private JwtEncoder jwtEncoder;
    private JwtProperties jwtProperties;
    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        jwtEncoder = mock(JwtEncoder.class);
        jwtProperties = new JwtProperties();
        jwtProperties.setIssuer("test-issuer");
        jwtProperties.setAccessTokenExpirationMinutes(15);
        jwtProperties.setRefreshTokenExpirationDays(7);

        tokenService = new TokenService(jwtEncoder, jwtProperties);
    }

    @Test
    void createAccessToken_shouldReturnEncodedToken() {
        AuthenticatedUserDTO user = new AuthenticatedUserDTO(1L, "testuser", List.of("USER"), "PUBLIC");
        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("access-token");
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

        String token = tokenService.createAccessToken(user);

        assertThat(token).isEqualTo("access-token");
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void createRefreshToken_shouldReturnEncodedToken() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("refresh-token");
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

        String token = tokenService.createRefreshToken(42L);

        assertThat(token).isEqualTo("refresh-token");
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void setRefreshTokenCookie_shouldSetCookieHeader() {
        HttpServletResponse response = mock(HttpServletResponse.class);
        ArgumentCaptor<String> headerCaptor = ArgumentCaptor.forClass(String.class);

        tokenService.setRefreshTokenCookie(response, "sample-token");

        verify(response).setHeader(eq("Set-Cookie"), headerCaptor.capture());
        String header = headerCaptor.getValue();

        assertThat(header).contains("refresh_token=sample-token");
        assertThat(header).contains("HttpOnly");
        assertThat(header).contains("Max-Age=604800"); // 7 days
    }

    @Test
    void createTokenResponse_shouldReturnCorrectDTO() {
        TokenResponseDTO dto = tokenService.createTokenResponse("jwt-token");

        assertThat(dto.getAccess_token()).isEqualTo("jwt-token");
        assertThat(dto.getToken_type()).isEqualTo("Bearer");
        assertThat(dto.getExpires_in()).isEqualTo(0);
    }
}
