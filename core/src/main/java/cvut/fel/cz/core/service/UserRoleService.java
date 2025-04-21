package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;

public interface UserRoleService {

    void promoteToOrganizer(User user);
    void demoteToUser(User user);
    void updateUserRole(User user, UserRole role);
}
