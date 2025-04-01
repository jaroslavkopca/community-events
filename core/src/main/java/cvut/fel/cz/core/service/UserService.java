package cvut.fel.cz.core.service;

import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import jakarta.validation.Valid;

public interface UserService {

    UserDTO getUserById(Long userId);

    UserDTO findByUsername(String username);

    UserDTO createUser(@Valid RegisterUserRequestDTO userDTO);

    UserDTO createUser(LoginRequestDTO request);

    void updateUser(UserDTO userDTO);

    void deleteUser(Long userId);

    boolean validateUser(LoginRequestDTO request);

}

