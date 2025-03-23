package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.service.UserService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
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

    @PostMapping("/login")
    public ServiceResponse<UserDTO> login(@RequestBody LoginRequestDTO request) {
        return requestHandler.handle("USER_LOGIN", () -> {
            UserDTO user = userService.findByUsername(request.getUsername());
            if (user == null) {
                user = userService.createUser(request);
            }
            return user;
        });
    }


}

