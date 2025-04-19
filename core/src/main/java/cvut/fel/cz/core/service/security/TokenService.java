package cvut.fel.cz.core.service.security;

import cvut.fel.cz.core.model.enums.UserRole;
import cz.cvut.fel.infrastructure.dto.request.internal.TokenRefreshRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class TokenService {

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    @Resource
    private RestClientFactory restClient;

    public String refreshUserToken(Long userId, String username, List<UserRole> roles) {
            var request = new TokenRefreshRequestDTO();
            request.setUserId(userId);
            request.setUsername(username);
            request.setRole(roles.getFirst().name());

            ServiceResponse<TokenResponseDTO> response = restClient.post(
                    "/auth-server/internal/token/refresh",
                    request,
                    TokenResponseDTO.class
            );

            if (!response.isSuccess() || response.getPayload() == null) {
                log.error("Token refresh failed: {}", response.getMessages());
                throw new ServiceHttpException("Failed to refresh token", HttpStatus.UNAUTHORIZED);
            }

            return response.getPayload().getAccess_token();
    }
}
