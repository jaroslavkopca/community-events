package cvut.fel.cz.authserver.controller;

import cvut.fel.cz.authserver.service.AuthService;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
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

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PostMapping("/refresh")
    public ServiceResponse<?> refreshUserToken(@RequestBody Long userId) {
        return requestHandler.handle(() -> {
                    authService.generateAccessToken(userId);
                    return null;
                })
                .error("auth.refresh.failure")
                .success("auth.refresh.success", r -> null);
    }

}
