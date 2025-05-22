package cvut.fel.cz.core.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.core.mapper.RegisterUserMapper;
import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import cvut.fel.cz.core.service.UserRoleService;
import cvut.fel.cz.core.service.UserServiceImpl;
import cvut.fel.cz.core.service.UserStatusService;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock private UserRepository userRepository;
    @Mock private UserMapper userMapper;
    @Mock private RegisterUserMapper registerUserMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserStatusService userStatusService;
    @Mock private UserRoleService userRoleService;

    private User user;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setUsername("tester");
        user.setPassword("encoded");
        user.setStatus(UserStatus.ONLINE);
        user.setRoles(List.of(UserRole.USER));
    }

    @Test
    void getUserById_shouldReturnUserDTO_whenExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toDTO(user, UserDTO.class)).thenReturn(new UserDTO());

        UserDTO result = userService.getUserById(1L);
        assertThat(result).isNotNull();
    }

    @Test
    void findByUsername_shouldReturnUserDTO_whenExists() {
        when(userRepository.findByUsername("tester")).thenReturn(Optional.of(user));
        when(userMapper.toDTO(user)).thenReturn(new UserDTO());

        UserDTO result = userService.findByUsername("tester");
        assertThat(result).isNotNull();
    }

    @Test
    void registerUser_shouldSave_whenUsernameAndEmailUnique() {
        RegisterUserRequestDTO req = new RegisterUserRequestDTO("email@test.com", "tester", "pwd", "John", "Doe");
        when(userRepository.existsByUsername("tester")).thenReturn(false);
        when(userRepository.existsByEmail("email@test.com")).thenReturn(false);
        when(registerUserMapper.toEntity(req)).thenReturn(user);
        when(userMapper.toDTO(user)).thenReturn(new UserDTO());

        UserDTO result = userService.registerUser(req);
        assertThat(result).isNotNull();
        verify(userRepository).save(user);
    }

    @Test
    void registerUser_shouldThrow_whenUsernameExists() {
        RegisterUserRequestDTO req = new RegisterUserRequestDTO("email@test.com", "tester", "pwd", null, null);
        when(userRepository.existsByUsername("tester")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerUser(req))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void authenticateUser_shouldReturnAuthDTO_whenValidCredentials() {
        LoginRequestDTO login = new LoginRequestDTO("tester", "pwd");
        when(userRepository.findByUsername("tester")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pwd", "encoded")).thenReturn(true);

        AuthenticatedUserDTO result = userService.authenticateUser(login);
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(1L);
    }

    @Test
    void authenticateUser_shouldReturnNull_whenPasswordInvalid() {
        LoginRequestDTO login = new LoginRequestDTO("tester", "wrong");
        when(userRepository.findByUsername("tester")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        AuthenticatedUserDTO result = userService.authenticateUser(login);
        assertThat(result).isNull();
    }

    @Test
    void getAuthenticatedUser_shouldReturnDTO_whenUserExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        AuthenticatedUserDTO result = userService.getAuthenticatedUser(1L);

        assertThat(result).isNotNull();
        assertThat(result.username()).isEqualTo("tester");
        assertThat(result.roles()).contains("USER");
    }

    @Test
    void getAuthenticatedUser_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.getAuthenticatedUser(2L))
                .isInstanceOf(ServiceHttpException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void updateUserStatus_shouldUpdate_whenValid() {
        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getStatus).thenReturn("ONLINE");
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            userService.updateUserStatus(1L, new UserStatusUpdateRequestDTO("PUBLIC", 0.0, 0.0));

            verify(userStatusService).updateUserStatus(eq(user), any());
        }
    }

    @Test
    void updateUserStatus_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUserStatus(1L, new UserStatusUpdateRequestDTO("PUBLIC", 0.0, 0.0)))
                .isInstanceOf(ServiceHttpException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void getUserRoles_shouldReturnRoles() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        List<UserRole> roles = userService.getUserRoles(1L);

        assertThat(roles).containsExactly(UserRole.USER);
    }

    @Test
    void getUserRoles_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserRoles(1L))
                .isInstanceOf(ServiceHttpException.class);
    }

    @Test
    void deleteUser_shouldDeleteById() {
        userService.deleteUser(1L);
        verify(userRepository).deleteById(1L);
    }

}
