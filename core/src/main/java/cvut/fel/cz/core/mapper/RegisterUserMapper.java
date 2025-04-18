package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting {@link RegisterUserRequestDTO} to {@link User}.
 */
@Component
public class RegisterUserMapper extends GenericMapper<User, RegisterUserRequestDTO> {

    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * Convert {@link RegisterUserRequestDTO} to {@link User} with encoded password and default role/status.
     *
     * @param request the registration request DTO
     * @return the user entity
     */
    public User toEntity(RegisterUserRequestDTO request) {
        User user = super.toEntity(request, User.class);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(List.of(UserRole.USER));
        user.setStatus(UserStatus.OFFLINE);
        return user;
    }

}
