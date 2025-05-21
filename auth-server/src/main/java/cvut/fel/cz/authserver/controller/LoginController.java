package cvut.fel.cz.authserver.controller;

import cvut.fel.cz.authserver.service.AuthService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.TokenResponseDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.function.Function;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handle login and logout endpoints for password-based authentication flow.
 *
 * Authenticate users via core-service, issue access and refresh tokens,
 * and store the refresh token in an HTTP-only cookie.
 */
@RestController
@RequestMapping("/custom")
public class LoginController {

    @Resource private AuthService authService;
    @Resource private RequestHandler requestHandler;

    @PostMapping("/login")
    public ServiceResponse<TokenResponseDTO> login(@RequestBody LoginRequestDTO request, HttpServletResponse response) {
        return requestHandler.handle(() -> authService.login(request, response))
                .error("auth.login.failure")
                .success("auth.login.success", Function.identity());
    }

    @PostMapping("/register")
    public ServiceResponse<UserDTO> register(@Valid @RequestBody RegisterUserRequestDTO request) {
        return requestHandler
                .handle(() -> authService.register(request))
                .error("auth.register.failure")
                .success("auth.register.success", Function.identity());
    }

    @PostMapping("/logout")
    public ServiceResponse<?> logout(HttpServletRequest request, HttpServletResponse response) {
        return requestHandler.handleVoid(() -> authService.logout(request, response))
                .error("auth.logout.failure")
                .success("auth.logout.success", r -> null);
    }

 }
