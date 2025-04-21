package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import cvut.fel.cz.core.service.security.TokenService;
import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class UserStatusServiceImpl implements UserStatusService {

    @Resource
    private UserRepository userRepository;
    @Resource
    private TokenService tokenService;
    @Resource
    private SecureKafkaTemplate secureKafkaTemplate;
    @Resource
    private UserMapper userMapper;

    @Override
    public void updateUserStatus(User user, UserStatusUpdateRequestDTO request) {
        UserStatus newStatus = UserStatus.valueOf(request.getStatus());

        validateStatusChange(user, newStatus, request);
        applyStatusEffects(user, newStatus, request);
        userRepository.save(user);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                tokenService.refreshUserToken(user.getId());
                emitUserStatusEvents(userMapper.toDTO(user));
            }
        });
    }

    private void validateStatusChange(User user, UserStatus newStatus, UserStatusUpdateRequestDTO request) {
        if (requiresLocation(newStatus) && (request.getLatitude() == null || request.getLongitude() == null)) {
            throw new ServiceHttpException("Location is required for status: " + newStatus, HttpStatus.BAD_REQUEST);
        }
    }

    private void applyStatusEffects(User user, UserStatus newStatus, UserStatusUpdateRequestDTO request) {
        user.setStatus(newStatus);
        if (request.getLatitude() != null && request.getLongitude() != null) {
            Location location = new Location(request.getLatitude(), request.getLongitude());
            user.setLocation(location);
        }
    }

    private void emitUserStatusEvents(UserDTO user) {
        secureKafkaTemplate.send("update-map-user", new UserStatusUpdatedEvent(user));
    }

    private boolean requiresLocation(UserStatus status) {
        return status == UserStatus.PUBLIC || status == UserStatus.ORGANIZING;
    }

}
