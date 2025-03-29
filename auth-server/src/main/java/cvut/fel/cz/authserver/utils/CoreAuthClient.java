package cvut.fel.cz.authserver.utils;

import cvut.fel.cz.authserver.model.LoginRequest;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Handles remote authentication and role lookup by communicating with the core-service over HTTP.
 *
 * <p>This utility wraps HTTP calls to the core-service endpoints responsible for:
 * <ul>
 *     <li>Validating username and password combinations</li>
 *     <li>Fetching role assignments for a given user</li>
 * </ul>
 * </p>
 *
 * <p>This client decouples the auth-server from user management logic, which lives in the core-service.</p>
 */
@Component
public class CoreAuthClient {

    @Resource
    private RestClientFactory restClient;

    public boolean validateUser(String username, String password) {
        try {
            LoginRequest request = new LoginRequest(username, password);

            // If the core service returns a token or 200, we treat it as success
            ServiceResponse<UserDTO> response = restClient.post("http://localhost:8085/api/core/auth/login", request, UserDTO.class);
            System.out.println(response);
            return true;

        } catch (Exception ex) {
            return false; // Or log the failure
        }
    }

    public List<String> fetchRolesForUser(String username) {
        try {
            ServiceResponse<List<String>> response = restClient.getList(
                    "http://localhost:8085/api/core/users/roles?username=" + username,
                    String.class
            );
            System.out.println(response);
            return response.getData();
        } catch (Exception e) {
            return List.of();
        }
    }
}
