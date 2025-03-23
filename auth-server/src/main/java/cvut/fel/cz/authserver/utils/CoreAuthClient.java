package cvut.fel.cz.authserver.utils;

import cvut.fel.cz.authserver.model.LoginRequest;
import cz.cvut.fel.infrastructure.http.RestClientFactory;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class CoreAuthClient {

    @Resource
    private RestClientFactory restClient;

    public boolean validateUser(String username, String password) {
        try {
            LoginRequest request = new LoginRequest(username, password);

            // If the core service returns a token or 200, we treat it as success
            ResponseEntity<Map> response = restClient.post("http://localhost:8085/api/core/auth/login", request, Map.class);
            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception ex) {
            return false; // Or log the failure
        }
    }

    public List<String> fetchRolesForUser(String username) {
        try {
            ResponseEntity<List<String>> response = restClient.get(
                    "http://localhost:8085/api/core/users/roles?username=" + username,
                    new ParameterizedTypeReference<>() {}
            );
            return response.getBody();
        } catch (Exception e) {
            return List.of(); // fallback
        }
    }
}
