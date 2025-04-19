package cvut.fel.cz.authserver.controller;

import cvut.fel.cz.authserver.service.AuthService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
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
 * Provide a refresh token endpoint for rotating access and refresh tokens.
 * Validate the refresh token, reject blacklisted or malformed tokens,
 * and return newly issued access and refresh tokens.
 */
@RestController
@RequestMapping("/token")
public class RefreshTokenController {

    @Resource private AuthService authService;
    @Resource private RequestHandler requestHandler;

    @PostMapping("/refresh")
    public ServiceResponse<TokenResponseDTO> refresh(HttpServletRequest request, HttpServletResponse response) {
        return requestHandler.handle(() -> authService.refresh(request, response))
                .error("auth.refresh.failure")
                .success("auth.refresh.success", Function.identity());
    }

}
