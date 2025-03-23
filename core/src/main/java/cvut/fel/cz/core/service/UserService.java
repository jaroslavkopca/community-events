package cvut.fel.cz.core.service;

import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;

public interface UserService {

    UserDTO getUserById(Long userId);

    UserDTO findByUsername(String username);

    UserDTO createUser(UserDTO userDTO);

    UserDTO createUser(LoginRequestDTO request);

    void updateUser(UserDTO userDTO);

    void deleteUser(Long userId);

}

