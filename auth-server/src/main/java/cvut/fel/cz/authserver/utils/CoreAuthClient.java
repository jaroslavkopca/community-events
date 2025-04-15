package cvut.fel.cz.authserver.utils;

import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.request.exception.UnauthorizedException;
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

    @Resource private RestClientFactory restClient;

    public Long validateAndGetUserId(String username, String password) {
        try {
            LoginRequestDTO request = new LoginRequestDTO(username, password);
            ServiceResponse<Long> response = restClient.post("/api/core/auth/validateLogin", request, Long.class);
            return (response != null && response.isSuccess()) ? response.getPayload() : null;
        } catch (Exception ex) {
            return null;
        }
    }

    public List<String> fetchRolesForUserId(Long userId) {
        try {
            ServiceResponse<List<String>> response =
                    restClient.getList("/api/core/users/roles?userId=" + userId, String.class);
            return response != null ? response.getPayload() : List.of();
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Combined method that returns both userId and roles.
     */
    public AuthResult authenticateAndFetchRoles(LoginRequestDTO request) {
        Long userId = validateAndGetUserId(request.getUsername(), request.getPassword());
        if (userId == null) throw new UnauthorizedException("Invalid credentials");
        List<String> roles = fetchRolesForUserId(userId);
        return new AuthResult(userId, roles);
    }

    public record AuthResult(Long userId, List<String> roles) {}


}
