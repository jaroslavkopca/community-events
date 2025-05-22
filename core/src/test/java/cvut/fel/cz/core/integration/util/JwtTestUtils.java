package cvut.fel.cz.core.integration.util;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

/**
 * Utility class for generating test JWT tokens.
 */
public class JwtTestUtils {

    private static final String SHARED_SECRET = "test-signing-key-must-be-long-enough-1234"; // 32+ chars for HS256

    public static String generateToken(String userId, String username, String status, String... roles) {
        try {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(userId)
                    .claim("roles", List.of(roles))
                    .claim("username", username)
                    .claim("status", status)
                    .issueTime(new Date())
                    .expirationTime(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                    .build();

            SignedJWT jwt = new SignedJWT(
                    new JWSHeader(JWSAlgorithm.HS256),
                    claims
            );

            JWSSigner signer = new MACSigner(SHARED_SECRET.getBytes(StandardCharsets.UTF_8));
            jwt.sign(signer);

            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to generate test JWT", e);
        }
    }
}
