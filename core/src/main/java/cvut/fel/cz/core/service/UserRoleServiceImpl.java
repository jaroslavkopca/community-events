package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import java.util.ArrayList;
import java.util.Collections;
import org.springframework.stereotype.Service;

@Service
public class UserRoleServiceImpl implements UserRoleService {

    @Override
    public void promoteToOrganizer(User user) {
        if (!user.getRoles().contains(UserRole.ORGANIZER)) {
            user.setRoles(new ArrayList<>(Collections.singleton(UserRole.ORGANIZER)));
        }
    }

    @Override
    public void demoteToUser(User user) {
        user.getRoles().remove(UserRole.ORGANIZER);
        if (!user.getRoles().contains(UserRole.USER)) {
            user.setRoles(new ArrayList<>(Collections.singleton(UserRole.USER)));
        }
    }

    @Override
    public void updateUserRole(User user, UserRole role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        switch (role) {
        case ORGANIZER:
            promoteToOrganizer(user);
            break;
        case USER:
            demoteToUser(user);
            break;
        default:
            throw new IllegalArgumentException("Invalid role: " + role);
        }
    }

}
