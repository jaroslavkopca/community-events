package cvut.fel.cz.core.service;

import cvut.fel.cz.core.DTO.UserDTO;
import cvut.fel.cz.core.DTO.request.LoginRequestDTO;

public interface UserService {

    UserDTO getUserById(Long userId);

    UserDTO findByUsername(String username);

    UserDTO createUser(UserDTO userDTO);

    UserDTO createUser(LoginRequestDTO request);

    void updateUser(UserDTO userDTO);

    void deleteUser(Long userId);

}

