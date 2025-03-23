package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.NotificationSettings;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import jakarta.annotation.Resource;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserRepository userRepository;
    @Resource
    private UserMapper userMapper;

    @Override
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userMapper.toDTO(user, UserDTO.class);
    }

    @Override
    public UserDTO findByUsername(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        return user.map(value -> userMapper.toDTO(value)).orElse(null);
    }

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        if (userRepository.existsUserByUsername(userDTO.getUsername())) {
            throw new DuplicateKeyException("Username already exists.");
        }
        userDTO.setEmail("pes");
        userRepository.save(userMapper.toEntity(userDTO));
        return userDTO;
    }

    @Override
    public UserDTO createUser(LoginRequestDTO userDTO) {
        if (userRepository.existsUserByUsername(userDTO.getUsername())) {
            throw new DuplicateKeyException("Username already exists.");
        }
        User user = createTestUser();
        user.setUsername(userDTO.getUsername());
        user.setPassword(userDTO.getPassword());
        user.setEmail(userDTO.getUsername() + "@gmail.com");
        return userMapper.toDTO(userRepository.save(user));
    }

    @Override
    public void updateUser(UserDTO userDTO) {
        userRepository.save(userMapper.toEntity(userDTO));
    }

    @Override
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    private static User createTestUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("testuser@example.com");
        user.setPassword("{noop}testpassword"); // use {noop} if no password encoder is applied
        user.setName("Test");
        user.setSurname("User");
        user.setRole(UserRole.USER); // or another enum constant like ADMIN
        user.setStatus(UserStatus.ONLINE); // or another enum constant like OFFLINE
        user.setNotificationSettings(new NotificationSettings());
        user.setOrganizing(false); // Optional, default is already false

        return user;
    }

}
