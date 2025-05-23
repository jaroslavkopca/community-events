package cvut.fel.cz.authserver.utils;

import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import cz.cvut.fel.infrastructure.request.exception.UnauthorizedException;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.stereotype.Component;

/**
 * Handles remote authentication and role lookup by communicating with the core-service over HTTP.
 *
 * <p>This client decouples the auth-server from user management logic, which lives in the core-service.</p>
 */
@Component
public class CoreAuthClient {

    @Resource
    private RestClientFactory restClient;

    /**
     * Authenticates the user via core-service and fetches both user ID and assigned roles.
     *
     * @param request the login request with username and password
     * @return the authenticated user DTO (userId + roles)
     * @throws UnauthorizedException if the credentials are invalid
     */
    public AuthenticatedUserDTO authenticateUser(LoginRequestDTO request) {
        try {
            ServiceResponse<AuthenticatedUserDTO> response =
                    restClient.post("/api/core/auth/authenticateUser", request, AuthenticatedUserDTO.class);

            if (response != null && response.isSuccess() && response.getPayload() != null) {
                return response.getPayload();
            }

            throw new UnauthorizedException("Invalid credentials");
        } catch (Exception ex) {
            throw new UnauthorizedException("Authentication failed: " + ex.getMessage(), ex);
        }
    }

    public AuthenticatedUserDTO getUserPrincipal(Long userId) {
        try {
            ServiceResponse<AuthenticatedUserDTO> response =
                    restClient.get("/api/core/auth/user/" + userId, AuthenticatedUserDTO.class);

            if (response != null && response.isSuccess() && response.getPayload() != null) {
                return response.getPayload();
            }

            throw new UnauthorizedException("Unable to retrieve user principal");
        } catch (Exception ex) {
            throw new UnauthorizedException("Fetching user principal failed: " + ex.getMessage(), ex);
        }
    }

    public void logoutUser(Long userId) {
        try {
            ServiceResponse<?> response = restClient.patch("/api/core/users/status/" + userId,
                    new UserStatusUpdateRequestDTO("OFFLINE", null, null),
                    Void.class);

            if (response == null || !response.isSuccess()) {
                throw new UnauthorizedException("Unable to logout user");
            }
        } catch (Exception ex) {
            throw new UnauthorizedException("Logout failed: " + ex.getMessage(), ex);
        }
    }

    public UserDTO registerUser(@Valid RegisterUserRequestDTO request) {
        try {
            ServiceResponse<UserDTO> response =
                    restClient.post("/api/core/auth/register", request, UserDTO.class);

            if (response != null && response.isSuccess() && response.getPayload() != null) {
                return response.getPayload();
            }
            throw new UnauthorizedException("Unable to register user.");
        } catch (Exception ex) {
            throw new UnauthorizedException("Fetching user failed: " + ex.getMessage(), ex);
        }
    }

}
