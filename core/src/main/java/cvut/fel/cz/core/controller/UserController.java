package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.service.UserService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.function.Function;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/users")
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private RequestHandler requestHandler;

    @GetMapping
    public ServiceResponse<List<UserDTO>> getAllUsers() {
        return requestHandler.handle(() -> userService.getAllUsers())
                .error("user.list.failure")
                .success("user.list.success", Function.identity());
    }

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
    public ServiceResponse<List<String>> getRoles(@RequestParam Long userId) {
        return requestHandler.handle(() -> {
                    return userService.getUserRoles(userId).stream().map(Enum::toString).toList();
                })
                .error("user.role.fetch.failure")
                .success("user.role.fetch.success", Function.identity());
    }

    @PatchMapping("/status")
    public ServiceResponse<?> updateStatus(
            @RequestBody UserStatusUpdateRequestDTO request
    ) {
        return requestHandler.handle(() -> {
            userService.updateUserStatus(SecurityUtils.getUserId(), request);
            return null;
        })
        .error("user.status.failure")
        .success("user.status.updated", r-> null);
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PatchMapping("/status/{id}")
    public ServiceResponse<?> updateStatusInternal(
            @PathVariable Long id,
            @RequestBody UserStatusUpdateRequestDTO request) {
        return requestHandler.handle(() -> {
                    userService.updateUserStatus(id, request);
                    return null;
                })
                .error("user.status.failure")
                .success("user.status.updated", r-> null);
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @GetMapping("/{userId}")
    public ServiceResponse<?> getUserInternal(
            @PathVariable Long userId) {
        return requestHandler.handle(() -> userService.getUserById(userId))
                .error("user.chatStatus.failure")
                .success("user.chatStatus.updated", Function.identity());
    }

    @PostMapping("/{userId}/avatar")
    public ServiceResponse<?> uploadAvatar(@PathVariable Long userId,
            @RequestParam("file") MultipartFile file) {
        return requestHandler.handle(() -> userService.saveUserAvatarToDisk(userId, file))
                .error("user.chatStatus.failure")
                .success("user.chatStatus.updated", Function.identity());
    }

}
