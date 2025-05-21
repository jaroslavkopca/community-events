package cvut.fel.cz.authserver.service;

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
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String REFRESH_TOKEN = "refresh_token";

    private final JwtDecoder jwtDecoder;
    private final TokenBlacklist tokenBlacklist;
    private final CoreAuthClient coreAuthClient;
    private final TokenService tokenService;
    @Resource
    private SecureKafkaTemplate secureKafkaTemplate;

    public TokenResponseDTO login(LoginRequestDTO request, HttpServletResponse response) {
        AuthenticatedUserDTO auth = coreAuthClient.authenticateUser(request);
        AuthenticatedUserDTO user = coreAuthClient.getUserPrincipal(auth.userId());

        String accessToken = tokenService.createAccessToken(user);
        String refreshToken = tokenService.createRefreshToken(user.userId());

        tokenService.setRefreshTokenCookie(response, refreshToken);
        return tokenService.createTokenResponse(accessToken);
    }

    public TokenResponseDTO refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.extractCookie(request, REFRESH_TOKEN);
        if (refreshToken == null) throw new ServiceHttpException("Missing refresh token", HttpStatus.BAD_REQUEST);
        if (tokenBlacklist.isBlacklisted(refreshToken)) throw new ServiceHttpException("Token is blacklisted", HttpStatus.BAD_REQUEST);

        Jwt decoded = jwtDecoder.decode(refreshToken);
        if (!REFRESH_TOKEN.equals(decoded.getClaimAsString("type"))) throw new ServiceHttpException("Invalid token type", HttpStatus.BAD_REQUEST);

        Long userId = decoded.getClaim("userId");
        var user = coreAuthClient.getUserPrincipal(userId);

        String accessToken = tokenService.createAccessToken(user);
        String rotatedRefreshToken = tokenService.createRefreshToken(user.userId());

        tokenService.setRefreshTokenCookie(response, rotatedRefreshToken);
        return tokenService.createTokenResponse(accessToken);
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.extractCookie(request, REFRESH_TOKEN);
        if (refreshToken != null) {
            try {
                Jwt decoded = jwtDecoder.decode(refreshToken);
                tokenBlacklist.blacklist(refreshToken, decoded.getExpiresAt());
            } catch (Exception ignored) {}
        }

        coreAuthClient.logoutUser(SecurityUtils.getUserId());

        ResponseCookie cleared = ResponseCookie.from(REFRESH_TOKEN, "")
                .httpOnly(true).path("/").maxAge(0).sameSite("Lax").build();
        response.setHeader("Set-Cookie", cleared.toString());
    }

    public void generateAccessToken(Long userId) {
        AuthenticatedUserDTO user = coreAuthClient.getUserPrincipal(userId);
        String accessToken = tokenService.createAccessToken(user);
        secureKafkaTemplate.send("community-events.client-updates",
                new UpdateMessage("USER_TOKEN", "user/token/" + userId, Map.of("token", accessToken)));
    }

    public UserDTO register(@Valid RegisterUserRequestDTO request) {
        return coreAuthClient.registerUser(request);
    }

}
