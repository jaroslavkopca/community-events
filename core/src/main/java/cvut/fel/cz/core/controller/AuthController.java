package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.security.AuthTokenClient;
import cvut.fel.cz.core.service.UserService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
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
    private AuthTokenClient authTokenClient;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        UserDTO user = userService.findByUsername(request.getUsername());
        if (user == null) {
            user = userService.createUser(request);
        }

        return ResponseEntity.ok(user);
    }

}

