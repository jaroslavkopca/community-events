package cvut.fel.cz.core.service;

import cvut.fel.cz.core.DTO.UserDTO;

public interface UserService {
    UserDTO registerUser(String username);
//    UserResponse getUserById(Long userId);
//    UserResponse getUserByUsername(String username);
    void deleteUser(Long userId);
}

