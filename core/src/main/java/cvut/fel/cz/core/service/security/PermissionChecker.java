package cvut.fel.cz.core.service.security;

import cvut.fel.cz.core.model.Event;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.repository.UserRepository;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import cz.cvut.fel.infrastructure.request.exception.UnauthorizedException;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PermissionChecker {

    @Resource
    private UserRepository userRepository;

    public User currentUser() {
        return Optional.ofNullable(SecurityUtils.getUserId())
                .flatMap(userRepository::findById)
                .orElseThrow(() -> new UnauthorizedException(withContext("User must be logged in.")));
    }

    public void requireRole(UserRole role) {
        User user = currentUser();
        if (!user.getRoles().contains(role)) {
            throw new UnauthorizedException(withContext("Required role: " + role));
        }
    }

    public void requireEventOwnership(Event event) {
        User user = currentUser();
        if (!event.getOrganizer().getId().equals(user.getId())) {
            throw new UnauthorizedException(withContext("You are not the organizer of this event."));
        }
    }

    public void requireOrganizingNothing(User user) {
        if (user.isOrganizing()) {
            throw new ServiceHttpException(withContext("You are already organizing an event."), HttpStatus.BAD_REQUEST);
        }
    }

    private String withContext(String message) {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (int i = 2; i < stackTrace.length; i++) {
            StackTraceElement frame = stackTrace[i];
            String className = frame.getClassName();
            if (!className.startsWith("cvut.fel.cz.core.service.security")) {
                return message + " (called from " + className + "." + frame.getMethodName() + ":" + frame.getLineNumber() + ")";
            }
        }
        return message;
    }
}
