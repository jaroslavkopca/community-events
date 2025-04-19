package cvut.fel.cz.authserver.controller;

import cvut.fel.cz.authserver.service.AuthService;
import cz.cvut.fel.infrastructure.dto.request.internal.TokenRefreshRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.function.Function;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * This endpoint is intended to be used internally by other services.
 */
@RestController
@RequestMapping("/internal/token")
public class RefreshTokenInternalController {

    @Resource private AuthService authService;
    @Resource private RequestHandler requestHandler;

    @PostMapping("/refresh")
    public ServiceResponse<TokenResponseDTO> refreshUserToken(@RequestBody TokenRefreshRequestDTO request) {
        return requestHandler.handle(() -> authService.generateAccessToken(request.getUserId(), request.getUsername(), request.getRole()))
                .error("auth.refresh.failure")
                .success("auth.refresh.success", Function.identity());
    }

}
