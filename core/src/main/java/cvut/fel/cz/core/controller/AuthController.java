package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.service.UserService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.function.Function;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Resource
    private UserService userService;
    @Resource
    private RequestHandler requestHandler;
    
    

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PostMapping("/authenticateUser")
    public ServiceResponse<AuthenticatedUserDTO> authenticateUser(@RequestBody LoginRequestDTO request) {
        return requestHandler
                .handle(() -> userService.authenticateUser(request))
                .error("auth.login.failure")
                .success("auth.login.success", Function.identity());
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PostMapping("/register")
    public ServiceResponse<UserDTO> registerUser(@Valid @RequestBody RegisterUserRequestDTO request) {
        return requestHandler
                .handle(() -> userService.registerUser(request))
                .error("auth.register.failure")
                .success("auth.register.success", Function.identity());
    }

    @GetMapping("/user/{userId}")
    public ServiceResponse<AuthenticatedUserDTO> getAuthenticatedUser(@PathVariable Long userId) {
        return requestHandler
                .handle(() -> userService.getAuthenticatedUser(userId))
                .error("auth.user.fetch.failure")
                .success("auth.user.fetch.success", Function.identity());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ServiceResponse<AuthenticatedUserDTO> getCurrentUser() {
        return requestHandler.handle(() -> userService.getAuthenticatedUser(SecurityUtils.getUserId()))
                .error("auth.user.fetch.failure").success("auth.user.fetch.success", Function.identity());
    }

}
