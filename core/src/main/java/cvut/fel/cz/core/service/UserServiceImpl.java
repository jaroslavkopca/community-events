package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.RegisterUserMapper;
import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
    @Resource
    private UserStatusService userStatusService;
    @Resource
    private UserRoleService userRoleService;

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
                        user.getId(), null, null, null
                ))
                .orElse(null);
    }

    @Override
    public AuthenticatedUserDTO getAuthenticatedUser(Long userId) {
        return userRepository.findById(userId)
                .map(user -> new AuthenticatedUserDTO(
                        user.getId(),
                        user.getUsername(),
                        user.getRoles().stream().map(Enum::name).toList(),
                        user.getStatus().name()
                ))
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, UserStatusUpdateRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.BAD_REQUEST));
        if (UserStatus.valueOf(SecurityUtils.getStatus()) == UserStatus.ORGANIZING || UserStatus.valueOf(SecurityUtils.getStatus()) == UserStatus.PARTICIPATING) {
            throw new ServiceHttpException("User cannot be organizing or participating event.", HttpStatus.BAD_REQUEST);
        }
        userStatusService.updateUserStatus(user, request);
    }

    @Override
    @Transactional
    public void updateUserStatus(User user, UserStatusUpdateRequestDTO request) {
        userStatusService.updateUserStatus(user, request);
    }

    @Override
    @Transactional
    public void updateUserRole(User user, UserRole role) {
        userRoleService.updateUserRole(user, role);
    }

    public List<UserRole> getUserRoles(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.BAD_REQUEST));
        return user.getRoles();
    }

    public String saveUserAvatarToDisk(Long userId, MultipartFile file) {
        try {
            String uploadDir = "uploads/avatars/";
            Files.createDirectories(Paths.get(uploadDir));
            String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + filename);
            file.transferTo(filePath);

            String avatarUrl = "/static/" + filename;
            userRepository.updateAvatarUrl(userId, avatarUrl);
            return avatarUrl;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store avatar", e);
        }
    }


}
