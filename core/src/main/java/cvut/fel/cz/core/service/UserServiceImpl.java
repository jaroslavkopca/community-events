package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.RegisterUserMapper;
import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
import cz.cvut.fel.infrastructure.dto.kafka.message.UpdateMessage;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserRepository userRepository;
    @Resource
    private UserMapper userMapper;
    @Resource
    private RegisterUserMapper registerUserMapper;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource(name = "secureKafkaTemplate")
    private SecureKafkaTemplate kafkaTemplate;

    @Override
    public List<UserDTO> getAllUsers(){
        return userMapper.toDTOList(userRepository.findAll());
    }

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
    public UserDTO registerUser(RegisterUserRequestDTO request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateKeyException("Username already exists.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateKeyException("Email already exists.");
        }
        User user = registerUserMapper.toEntity(request);

        userRepository.save(user);
        return userMapper.toDTO(user);
    }

    @Override
    public void updateUser(UserDTO userDTO) {
        userRepository.save(userMapper.toEntity(userDTO));
    }

    @Override
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    @Override
    public AuthenticatedUserDTO authenticateUser(LoginRequestDTO request) {
        return userRepository.findByUsername(request.getUsername())
                .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPassword()))
                .map(user -> new AuthenticatedUserDTO(
                        user.getId(),
                        user.getRoles().stream()
                                .map(Enum::toString)
                                .collect(Collectors.toList())
                ))
                .orElse(null);
    }

    @Override
    public void updateUserStatus(Long userId, UserStatusUpdateRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.BAD_REQUEST));
        user.setStatus(UserStatus.valueOf(request.getStatus()));
        userRepository.save(user);

        Location location = new Location();
        location.setLongitude(request.getLongitude());
        location.setLatitude(request.getLatitude());
        user.setLocation(location);

        kafkaTemplate.send("user-status-updated", new UserStatusUpdatedEvent(userMapper.toDTO(user), request.getStatus()));
        kafkaTemplate.send("community-events.client-updates",
                new UpdateMessage("USER_STATUS", "user/status/" + user.getId(), Map.of(
                        "id", userId,
                        "status", user.getStatus().name(),
                        "role", user.getRoles().getFirst()
                ))
        );
    }

    @Override
    public void markUserAsOrganizer(Long userId, Location location) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.BAD_REQUEST));
        user.setOrganizing(true);
        updateUserStatus(userId, new UserStatusUpdateRequestDTO(UserStatus.ORGANIZING.toString(), location.getLatitude(), location.getLongitude()));
        if (!user.getRoles().contains(UserRole.ORGANIZER)) {
            user.setRoles(new ArrayList<>(Collections.singleton(UserRole.ORGANIZER)));
        }
        userRepository.save(user);
    }

    public List<UserRole> getUserRoles(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.BAD_REQUEST));
        return user.getRoles();
    }

}
