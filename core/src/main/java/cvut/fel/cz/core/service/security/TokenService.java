package cvut.fel.cz.core.service.security;

import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class TokenService {

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    @Resource
    private RestClientFactory restClient;

    public void refreshUserToken(Long userId) {
            ServiceResponse<?> response = restClient.post(
                    "/auth-server/internal/token/refresh",
                    userId,
                    TokenResponseDTO.class
            );

            if (!response.isSuccess()) {
                log.error("Token refresh failed: {}", response.getMessages());
                throw new ServiceHttpException("Failed to refresh token", HttpStatus.UNAUTHORIZED);
            }
    }

}
