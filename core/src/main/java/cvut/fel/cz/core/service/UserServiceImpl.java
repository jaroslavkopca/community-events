package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.RegisterUserMapper;
import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import cvut.fel.cz.core.service.security.TokenService;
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
import jakarta.transaction.Transactional;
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
    @Resource
    private TokenService tokenService;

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

        if (request.getStatus().equals(UserStatus.ORGANIZING.name())) {
            if (!user.getRoles().contains(UserRole.ORGANIZER)) {
                user.setRoles(new ArrayList<>(Collections.singleton(UserRole.ORGANIZER)));
                user.setOrganizing(true);
            }
        } else {
            if (!user.getRoles().contains(UserRole.USER)) {
                user.setRoles(new ArrayList<>(Collections.singleton(UserRole.USER)));
                user.setOrganizing(false);
                user.setOrganizedEvent(null);
            }
        }

        String newAccessToken = tokenService.refreshUserToken(user.getId(), user.getUsername(), user.getRoles());

        userRepository.save(user);

        kafkaTemplate.send("update-map-user", new UserStatusUpdatedEvent(userMapper.toDTO(user), request.getStatus()));
        kafkaTemplate.send("community-events.client-updates",
                new UpdateMessage("USER_STATUS", "user/status/" + user.getId(), Map.of(
                        "id", userId,
                        "status", user.getStatus().name(),
                        "role", user.getRoles().getFirst()
                ))
        );
        kafkaTemplate.send("community-events.client-updates",
                new UpdateMessage("USER_STATUS", "user/token/" + user.getId(), Map.of(
                        "token" , newAccessToken
                ))
        );
    }

    // SHIT naming :)
    @Override
    @Transactional
    public void markUserAsOrganizer(User user, Location location) {
        updateUserStatus(user.getId(), new UserStatusUpdateRequestDTO(UserStatus.ORGANIZING.name(), location.getLatitude(), location.getLongitude()));
    }
    @Override
    @Transactional
    public void markUserAsUser(User user) {
        updateUserStatus(user.getId(), new UserStatusUpdateRequestDTO(UserStatus.OFFLINE.name(), null, null));
    }

    public List<UserRole> getUserRoles(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.BAD_REQUEST));
        return user.getRoles();
    }

}
