package cvut.fel.cz.core.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import cvut.fel.cz.core.service.UserStatusServiceImpl;
import cvut.fel.cz.core.service.security.TokenService;
import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class UserStatusServiceTest {

    @InjectMocks
    private UserStatusServiceImpl userStatusService;

    @Mock private UserRepository userRepository;
    @Mock private TokenService tokenService;
    @Mock private SecureKafkaTemplate kafkaTemplate;
    @Mock private UserMapper userMapper;

    private User user;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setStatus(UserStatus.ONLINE);
    }

    @Test
    void updateUserStatus_shouldUpdateStatusAndEmitEvent_whenValidPublicStatus() {
        // Arrange
        UserStatusUpdateRequestDTO request = new UserStatusUpdateRequestDTO("PUBLIC", 50.0, 14.4);
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);

        when(userMapper.toDTO(user)).thenReturn(userDTO);

        // Capture the transactional synchronization
        TransactionSynchronizationManager.initSynchronization();

        // Act
        userStatusService.updateUserStatus(user, request);

        // Simulate transaction commit
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(TransactionSynchronization::afterCommit);
        TransactionSynchronizationManager.clearSynchronization();

        // Assert
        assertThat(user.getStatus()).isEqualTo(UserStatus.PUBLIC);
        assertThat(user.getLocation()).isEqualTo(new Location(50.0, 14.4));
        verify(userRepository).save(user);
        verify(tokenService).refreshUserToken(1L);
        verify(kafkaTemplate).send(eq("update-map-user"), any(UserStatusUpdatedEvent.class));
    }

    @Test
    void updateUserStatus_shouldThrow_whenLocationRequiredButMissing() {
        UserStatusUpdateRequestDTO request = new UserStatusUpdateRequestDTO("PUBLIC", null, null);

        assertThatThrownBy(() -> userStatusService.updateUserStatus(user, request))
                .isInstanceOf(ServiceHttpException.class)
                .hasMessageContaining("Location is required")
                .hasFieldOrPropertyWithValue("status", HttpStatus.BAD_REQUEST);

        verify(userRepository, never()).save(any());
        verify(tokenService, never()).refreshUserToken(any());
    }

    @Test
    void updateUserStatus_shouldUpdateStatusOnly_whenLocationNotRequired() {
        UserStatusUpdateRequestDTO request = new UserStatusUpdateRequestDTO("ONLINE", null, null);
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);

        when(userMapper.toDTO(user)).thenReturn(userDTO);
        TransactionSynchronizationManager.initSynchronization();

        userStatusService.updateUserStatus(user, request);

        TransactionSynchronizationManager.getSynchronizations()
                .forEach(TransactionSynchronization::afterCommit);
        TransactionSynchronizationManager.clearSynchronization();

        assertThat(user.getStatus()).isEqualTo(UserStatus.ONLINE);
        assertThat(user.getLocation()).isNull();

        verify(userRepository).save(user);
        verify(tokenService).refreshUserToken(1L);
        verify(kafkaTemplate).send(eq("update-map-user"), any(UserStatusUpdatedEvent.class));
    }

}
