package cvut.fel.cz.authserver.utils;

import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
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
            LoginRequestDTO request = new LoginRequestDTO(username, password);
            ServiceResponse<Boolean> response = restClient.post("/api/core/auth/validateLogin", request, Boolean.class);
            return response.isSuccess() && Boolean.TRUE.equals(response.getData());
        } catch (Exception ex) {
            return false;
        }
    }


    public List<String> fetchRolesForUser(String username) {
        try {
            ServiceResponse<List<String>> response = restClient.getList(
                    "/api/core/users/roles?username=" + username,
                    String.class
            );
            System.out.println(response);
            return response.getData();
        } catch (Exception e) {
            return List.of();
        }
    }

}
