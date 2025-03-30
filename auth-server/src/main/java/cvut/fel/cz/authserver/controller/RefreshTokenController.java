package cvut.fel.cz.authserver.controller;

import cvut.fel.cz.authserver.utils.CookieUtil;
import cvut.fel.cz.authserver.utils.TokenBlacklist;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Provide a refresh token endpoint for rotating access and refresh tokens.
 *
 * Validate the refresh token, reject blacklisted or malformed tokens,
 * and return newly issued access and refresh tokens.
 */
@RestController
@RequestMapping("/token")
public class RefreshTokenController {

    @Resource
    private JwtEncoder jwtEncoder;

    @Resource
    private JwtDecoder jwtDecoder;

    @Resource
    private TokenBlacklist tokenBlacklist;

    /**
     * Handle refresh token rotation request.
     *
     * Decode refresh token from cookie, check blacklist, validate claims,
     * and return new access + refresh tokens if valid.
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.extractCookie(request, "refresh_token");
        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Missing refresh token"));
        }
        if (tokenBlacklist.isBlacklisted(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Token blacklisted"));
        }

        try {
            Jwt decoded = jwtDecoder.decode(refreshToken);

            if (!"refresh_token".equals(decoded.getClaimAsString("type"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid token type"));
            }

            String username = decoded.getSubject();
            Instant now = Instant.now();

            JwtClaimsSet newAccess = JwtClaimsSet.builder()
                    .issuer("http://localhost:8090")
                    .issuedAt(now)
                    .expiresAt(now.plus(15, ChronoUnit.MINUTES))
                    .subject(username)
                    .claim("username", username)
                    .build();

            JwtClaimsSet newRefresh = JwtClaimsSet.builder()
                    .issuer("http://localhost:8090")
                    .issuedAt(now)
                    .expiresAt(now.plus(7, ChronoUnit.DAYS))
                    .subject(username)
                    .claim("username", username)
                    .claim("type", "refresh_token")
                    .build();

            String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(newAccess)).getTokenValue();
            String refreshTokenRotated = jwtEncoder.encode(JwtEncoderParameters.from(newRefresh)).getTokenValue();

            response.addHeader("Set-Cookie", "refresh_token=" + refreshTokenRotated +
                    "; HttpOnly; Path=/; Max-Age=" + 7 * 24 * 60 * 60 + "; SameSite=Lax");

            return ResponseEntity.ok(Map.of("access_token", accessToken, "expires_in", 900));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid refresh token"));
        }
    }

}
