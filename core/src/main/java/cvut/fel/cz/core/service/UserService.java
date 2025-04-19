package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import jakarta.validation.Valid;
import java.util.List;

public interface UserService {

    List<UserDTO> getAllUsers();

    UserDTO getUserById(Long userId);

    UserDTO findByUsername(String username);

    UserDTO registerUser(@Valid RegisterUserRequestDTO userDTO);

    void updateUser(UserDTO userDTO);

    void deleteUser(Long userId);

    AuthenticatedUserDTO authenticateUser(LoginRequestDTO request);

    void updateUserStatus(Long userId, UserStatusUpdateRequestDTO request);

    List<UserRole> getUserRoles(Long userId);

    void markUserAsOrganizer(User user, Location location);

    void markUserAsUser(User user);

}
