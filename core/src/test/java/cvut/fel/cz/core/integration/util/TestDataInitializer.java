package cvut.fel.cz.core.integration.util;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("test")
public class TestDataInitializer {

    private final UserRepository userRepository;

    public TestDataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    @Transactional
    public void initDefaultData() {
        boolean exists = userRepository.findByUsername("testuser").isPresent();
        if (exists) return;

        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setName("Test");
        user.setSurname("User");
        user.setPassword("test");
        user.setStatus(UserStatus.PUBLIC);
        user.setRoles(List.of(UserRole.USER));
        user.setAvatarUrl(null);

        userRepository.save(user);
    }
}
