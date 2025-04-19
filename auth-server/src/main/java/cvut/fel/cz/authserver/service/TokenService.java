package cvut.fel.cz.authserver.service;

import cvut.fel.cz.authserver.config.JwtProperties;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import jakarta.annotation.Resource;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    @Resource
    private JwtEncoder jwtEncoder;
    @Resource
    private JwtProperties jwtProperties;

    public String createAccessToken(String username, Long userId, List<String> roles) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.getAccessTokenExpirationMinutes(), ChronoUnit.MINUTES))
                .subject(username)
                .claim("username", username)
                .claim("userId", userId)
                .claim("roles", roles)
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public TokenResponseDTO createTokenResponse(String token, List<String> roles) {
        return new TokenResponseDTO(token, "Bearer", (int) jwtProperties.getAccessTokenExpirationMinutes() * 60, roles);
    }
}
