package cvut.fel.cz.core.service;

import cvut.fel.cz.core.DTO.UserDTO;

public interface UserService {

    UserDTO getUserById(Long userId);

    UserDTO getUserByUsername(String username);

    UserDTO createUser(UserDTO userDTO);

    void updateUser(UserDTO userDTO);

    void deleteUser(Long userId);

}

