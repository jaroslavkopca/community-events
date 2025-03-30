package cvut.fel.cz.authserver.controller;

import cvut.fel.cz.authserver.utils.CookieUtil;
import cvut.fel.cz.authserver.utils.CoreAuthClient;
import cvut.fel.cz.authserver.utils.TokenBlacklist;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handle login and logout endpoints for password-based authentication flow.
 *
 * Authenticate users via core-service, issue access and refresh tokens,
 * and store the refresh token in an HTTP-only cookie.
 */
@RestController
@RequestMapping("/custom")
public class LoginController {

    @Resource
    private JwtEncoder jwtEncoder;

    @Resource
    private JwtDecoder jwtDecoder;

    @Resource
    private TokenBlacklist tokenBlacklist;

    @Resource
    private CoreAuthClient coreAuthClient;

    /**
     * Authenticate user credentials against core-service and issue access and refresh JWT tokens.
     * Store refresh token in a secure, HTTP-only cookie. Include roles in the access token payload.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request, HttpServletResponse response) {
        boolean isValid = coreAuthClient.validateUser(request.getUsername(), request.getPassword());
        if (!isValid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "invalid_credentials"));
        }

        List<String> roles = coreAuthClient.fetchRolesForUser(request.getUsername());
        Instant now = Instant.now();

        JwtClaimsSet accessTokenClaims = JwtClaimsSet.builder()
                .issuer("http://localhost:8090")
                .issuedAt(now)
                .expiresAt(now.plus(15, ChronoUnit.MINUTES))
                .subject(request.getUsername())
                .claim("username", request.getUsername())
                .claim("roles", roles)
                .build();

        JwtClaimsSet refreshTokenClaims = JwtClaimsSet.builder()
                .issuer("http://localhost:8090")
                .issuedAt(now)
                .expiresAt(now.plus(7, ChronoUnit.DAYS))
                .subject(request.getUsername())
                .claim("username", request.getUsername())
                .claim("type", "refresh_token")
                .build();

        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(accessTokenClaims)).getTokenValue();
        String refreshToken = jwtEncoder.encode(JwtEncoderParameters.from(refreshTokenClaims)).getTokenValue();

        response.addHeader("Set-Cookie", "refresh_token=" + refreshToken +
                "; HttpOnly; Path=/; Max-Age=" + 7 * 24 * 60 * 60 + "; SameSite=Lax");

        return ResponseEntity.ok(
                Map.of("access_token", accessToken, "expires_in", 900, "token_type", "Bearer"));
    }

    /**
     * Invalidate a refresh token and remove it from the client's browser.
     * Adds the token to a temporary blacklist and clears the cookie.
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.extractCookie(request, "refresh_token");;
        if (refreshToken != null) {
            try {
                Jwt decoded = jwtDecoder.decode(refreshToken);
                Instant exp = decoded.getExpiresAt();
                tokenBlacklist.blacklist(refreshToken, exp);
            } catch (Exception e) {
            }
        }

        ResponseCookie clearCookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true).path("/").maxAge(0).build();

        response.setHeader("Set-Cookie", clearCookie.toString());
        return ResponseEntity.noContent().build();
    }

}
