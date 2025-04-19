package cvut.fel.cz.authserver.service;

import cvut.fel.cz.authserver.config.JwtProperties;
import cvut.fel.cz.authserver.utils.CookieUtil;
import cvut.fel.cz.authserver.utils.CoreAuthClient;
import cvut.fel.cz.authserver.utils.TokenBlacklist;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Resource
    private JwtEncoder jwtEncoder;
    @Resource
    private JwtDecoder jwtDecoder;
    @Resource
    private TokenBlacklist tokenBlacklist;
    @Resource
    private CoreAuthClient coreAuthClient;
    @Resource
    private JwtProperties jwtProperties;
    @Resource
    private TokenService tokenService;

    public TokenResponseDTO login(LoginRequestDTO request, HttpServletResponse response) {
        AuthenticatedUserDTO authenticateUser = coreAuthClient.authenticateUser(request);
        Long userId = authenticateUser.userId();
        List<String> roles = authenticateUser.roles();

        Instant now = Instant.now();

        JwtClaimsSet accessTokenClaims = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.getAccessTokenExpirationMinutes(), ChronoUnit.MINUTES))
                .subject(request.getUsername())
                .claim("username", request.getUsername())
                .claim("userId", userId)
                .claim("roles", roles)
                .build();

        JwtClaimsSet refreshTokenClaims = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.getRefreshTokenExpirationDays(), ChronoUnit.DAYS))
                .subject(request.getUsername())
                .claim("username", request.getUsername())
                .claim("userId", userId)
                .claim("type", "refresh_token")
                .build();

        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(accessTokenClaims)).getTokenValue();
        String refreshToken = jwtEncoder.encode(JwtEncoderParameters.from(refreshTokenClaims)).getTokenValue();

        ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .sameSite("Lax")
                .build();
        response.setHeader("Set-Cookie", cookie.toString());

        return new TokenResponseDTO(accessToken, "Bearer",
                (int) jwtProperties.getAccessTokenExpirationMinutes() * 60, roles);
    }

    public TokenResponseDTO refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.extractCookie(request, "refresh_token");

        if (refreshToken == null) throw new IllegalArgumentException("Missing refresh token");
        if (tokenBlacklist.isBlacklisted(refreshToken)) throw new IllegalArgumentException("Token is blacklisted");

        Jwt decoded = jwtDecoder.decode(refreshToken);
        if (!"refresh_token".equals(decoded.getClaimAsString("type"))) {
            throw new IllegalArgumentException("Invalid token type");
        }

        String username = decoded.getSubject();
        Long userId = decoded.getClaim("userId");
        Instant now = Instant.now();

        JwtClaimsSet access = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.getAccessTokenExpirationMinutes(), ChronoUnit.MINUTES))
                .subject(username)
                .claim("username", username)
                .claim("userId", userId)
                .build();

        JwtClaimsSet newRefresh = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.getRefreshTokenExpirationDays(), ChronoUnit.DAYS))
                .subject(username)
                .claim("username", username)
                .claim("userId", userId)
                .claim("type", "refresh_token")
                .build();

        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(access)).getTokenValue();
        String refreshTokenRotated = jwtEncoder.encode(JwtEncoderParameters.from(newRefresh)).getTokenValue();

        ResponseCookie newCookie = ResponseCookie.from("refresh_token", refreshTokenRotated)
                .httpOnly(true).path("/").maxAge(7 * 24 * 60 * 60).sameSite("Lax").build();
        response.setHeader("Set-Cookie", newCookie.toString());

        return new TokenResponseDTO(accessToken, "Bearer", (int) jwtProperties.getAccessTokenExpirationMinutes() * 60, List.of());
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.extractCookie(request, "refresh_token");
        if (refreshToken != null) {
            try {
                Jwt decoded = jwtDecoder.decode(refreshToken);
                tokenBlacklist.blacklist(refreshToken, decoded.getExpiresAt());
            } catch (Exception ignored) {}
        }

        ResponseCookie cleared = ResponseCookie.from("refresh_token", "")
                .httpOnly(true).path("/").maxAge(0).sameSite("Lax").build();
        response.setHeader("Set-Cookie", cleared.toString());
    }

    public TokenResponseDTO generateAccessToken(Long userId, String username, String role) {
        String token = tokenService.createAccessToken(username, userId, List.of(role));
        return tokenService.createTokenResponse(token, List.of(role));
    }

}
