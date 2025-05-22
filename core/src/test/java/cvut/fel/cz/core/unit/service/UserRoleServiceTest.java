package cvut.fel.cz.core.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.service.UserRoleServiceImpl;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserRoleServiceTest {

    private UserRoleServiceImpl userRoleService;
    private User user;

    @BeforeEach
    void setup() {
        userRoleService = new UserRoleServiceImpl();
        user = new User();
    }

    @Test
    void promoteToOrganizer_shouldSetOrganizerRole_whenNotPresent() {
        user.setRoles(new ArrayList<>(List.of(UserRole.USER)));

        userRoleService.promoteToOrganizer(user);

        assertThat(user.getRoles()).containsExactly(UserRole.ORGANIZER);
    }

    @Test
    void promoteToOrganizer_shouldDoNothing_whenAlreadyOrganizer() {
        user.setRoles(new ArrayList<>(List.of(UserRole.ORGANIZER)));

        userRoleService.promoteToOrganizer(user);

        assertThat(user.getRoles()).containsExactly(UserRole.ORGANIZER);
    }

    @Test
    void demoteToUser_shouldRemoveOrganizerAndSetUser() {
        user.setRoles(new ArrayList<>(List.of(UserRole.ORGANIZER)));

        userRoleService.demoteToUser(user);

        assertThat(user.getRoles()).containsExactly(UserRole.USER);
    }

    @Test
    void demoteToUser_shouldNotAddDuplicateUserRole() {
        user.setRoles(new ArrayList<>(List.of(UserRole.USER, UserRole.ORGANIZER)));

        userRoleService.demoteToUser(user);

        assertThat(user.getRoles()).containsExactly(UserRole.USER);
    }

    @Test
    void updateUserRole_shouldPromoteToOrganizer() {
        user.setRoles(new ArrayList<>(List.of(UserRole.USER)));

        userRoleService.updateUserRole(user, UserRole.ORGANIZER);

        assertThat(user.getRoles()).containsExactly(UserRole.ORGANIZER);
    }

    @Test
    void updateUserRole_shouldDemoteToUser() {
        user.setRoles(new ArrayList<>(List.of(UserRole.ORGANIZER)));

        userRoleService.updateUserRole(user, UserRole.USER);

        assertThat(user.getRoles()).containsExactly(UserRole.USER);
    }

    @Test
    void updateUserRole_shouldThrow_whenInvalidRole() {
        assertThatThrownBy(() -> userRoleService.updateUserRole(user, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Role cannot be null");
    }

}
