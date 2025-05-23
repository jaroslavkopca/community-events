package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;

/**
 * Manage user role transitions between USER and ORGANIZER.
 *
 * <p>This service abstracts role assignment logic and ensures proper role sets
 * based on the user's participation in event organization.</p>
 */
public interface UserRoleService {

    /**
     * Promote a user to the ORGANIZER role.
     *
     * <p>This replaces all roles with a single ORGANIZER role.</p>
     *
     * @param user the user to promote
     */
    void promoteToOrganizer(User user);

    /**
     * Demote a user to the USER role.
     *
     * <p>This removes the ORGANIZER role and ensures USER role is present.</p>
     *
     * @param user the user to demote
     */
    void demoteToUser(User user);

    /**
     * Update the user’s role based on the given target role.
     *
     * <p>Supported roles: USER, ORGANIZER.</p>
     *
     * @param user the user to update
     * @param role the role to assign
     */
    void updateUserRole(User user, UserRole role);

}
