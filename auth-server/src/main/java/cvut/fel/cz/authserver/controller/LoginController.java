package cvut.fel.cz.authserver.controller;

import cvut.fel.cz.authserver.model.LoginRequest;
import cvut.fel.cz.authserver.utils.CoreAuthClient;
import jakarta.annotation.Resource;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes a custom login endpoint for username/password authentication using core-service validation.
 *
 * <p>This controller delegates authentication to the core-service via REST, and issues a signed JWT
 * for valid credentials. The JWT includes username and role claims and is valid for one hour.</p>
 *
 * <p>This login is used primarily for first-party web clients and follows a simplified token grant flow,
 * separate from standard OAuth2 login endpoints.</p>
 *
 * <p>If authentication fails, the response returns a 401 with an error message.</p>
 *
 * @see cvut.fel.cz.authserver.utils.CoreAuthClient
 * @see org.springframework.security.oauth2.jwt.JwtEncoder
 */
@RestController
@RequestMapping("/login")
public class LoginController {

    @Resource
    private JwtEncoder jwtEncoder;

    @Resource
    private CoreAuthClient coreAuthClient;

    @PostMapping
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        boolean isValid = coreAuthClient.validateUser(request.getUsername(), request.getPassword());
        if (!isValid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "invalid_credentials"));
        }

        List<String> roles = coreAuthClient.fetchRolesForUser(request.getUsername());

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("http://localhost:8090")
                .issuedAt(now)
                .expiresAt(now.plus(1, ChronoUnit.HOURS))
                .subject(request.getUsername())
                .claim("username", request.getUsername())
                .claim("roles", roles)
                .build();

        Jwt jwt = jwtEncoder.encode(JwtEncoderParameters.from(claims));
        return ResponseEntity.ok(
                Map.of("access_token", jwt.getTokenValue(), "expires_in", 3600, "token_type", "Bearer"));
    }

}


