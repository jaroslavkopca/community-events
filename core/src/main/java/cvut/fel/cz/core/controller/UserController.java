package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.service.UserService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.function.Function;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private RequestHandler requestHandler;

    @PutMapping
    public ServiceResponse<Void> updateUser(@Valid @RequestBody UserDTO userDTO) {
        return requestHandler.handle(() -> {
                    userService.updateUser(userDTO);
                    return null;
                })
                .error("user.update.failure")
                .success("user.update.success", r -> null);
    }

    @DeleteMapping("/{id}")
    public ServiceResponse<Void> deleteUser(@PathVariable Long id) {
        return requestHandler.handle(() -> {
                    userService.deleteUser(id);
                    return null;
                })
                .error("user.delete.failure")
                .success("user.delete.success", r -> null);
    }

    @GetMapping("/roles")
    public ServiceResponse<List<String>> getRoles(@RequestParam String username) {
        return requestHandler.handle(() -> {
                    UserDTO user = userService.findByUsername(username);
                    return List.of(user.getRole().toString());
                })
                .error("user.role.fetch.failure")
                .success("user.role.fetch.success", Function.identity());
    }

}
