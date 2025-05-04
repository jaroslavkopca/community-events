package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    List<UserDTO> getAllUsers();

    UserDTO getUserById(Long userId);

    UserDTO findByUsername(String username);

    UserDTO registerUser(@Valid RegisterUserRequestDTO userDTO);

    void updateUser(UserDTO userDTO);

    void deleteUser(Long userId);

    AuthenticatedUserDTO authenticateUser(LoginRequestDTO request);

    AuthenticatedUserDTO getAuthenticatedUser(Long userId);

    void updateUserStatus(Long userId, UserStatusUpdateRequestDTO request);

    void updateUserStatus(User user, UserStatusUpdateRequestDTO request);

    void updateUserRole(User user, UserRole role);

    List<UserRole> getUserRoles(Long userId);

    public String saveUserAvatarToDisk(Long userId, MultipartFile file);

}
