package cvut.fel.cz.core.integration;

import cvut.fel.cz.core.integration.components.TestInternalTokenProvider;
import cvut.fel.cz.core.integration.components.TestRestClientFactory;
import cvut.fel.cz.core.integration.util.JwtTestUtils;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @LocalServerPort
    private int port;

    @Resource
    private UserRepository userRepository;

    @Resource
    protected TestRestClientFactory restClient;

    @Resource
    protected TestInternalTokenProvider tokenProvider;

    @PostConstruct
    void initPort() {
        restClient.setPort(port);
    }

    protected void useTokenForTestUser() {
        User user = userRepository.findByUsername("testuser").orElseThrow();
        String token = JwtTestUtils.generateToken(
                String.valueOf(user.getId()), user.getUsername(), user.getStatus().name(), "USER"
        );
        tokenProvider.setToken(token);
    }

}
