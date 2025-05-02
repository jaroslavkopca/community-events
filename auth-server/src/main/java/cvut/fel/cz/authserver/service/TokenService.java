package cvut.fel.cz.authserver.service;

import cvut.fel.cz.authserver.config.JwtProperties;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenService {

    private static final String REFRESH_TOKEN = "refresh_token";

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public String createAccessToken(AuthenticatedUserDTO user) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.getAccessTokenExpirationMinutes(), ChronoUnit.MINUTES))
                .subject(user.userId().toString())
                .claim("userId", user.userId())
                .claim("username", user.username())
                .claim("roles", user.roles())
                .claim("status", user.status())
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public String createRefreshToken(Long userId) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.getRefreshTokenExpirationDays(), ChronoUnit.DAYS))
                .subject(userId.toString())
                .claim("userId", userId)
                .claim("type", REFRESH_TOKEN)
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN, refreshToken)
                .httpOnly(true)
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .sameSite("Lax")
                .build();
        response.setHeader("Set-Cookie", cookie.toString());
    }

    public TokenResponseDTO createTokenResponse(String accessToken) {
        return new TokenResponseDTO(accessToken, "Bearer",
                (int) jwtProperties.getAccessTokenExpirationMinutes() * 60);
    }
}
