package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.request.LoginRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.response.AuthenticatedUserDTO;
import jakarta.validation.Valid;
import java.util.List;

/**
 * Define user-related operations such as authentication, registration, status updates, and role management.
 */
public interface UserService {

    /**
     * Retrieve all users in the system.
     *
     * @return list of all user DTOs
     */
    List<UserDTO> getAllUsers();

    /**
     * Retrieve user details by ID.
     *
     * @param userId the user's unique identifier
     * @return user DTO if found, otherwise null or error
     */
    UserDTO getUserById(Long userId);

    /**
     * Find a user by their username.
     *
     * @param username the username to search for
     * @return user DTO if found, otherwise null
     */
    UserDTO findByUsername(String username);

    /**
     * Register a new user with validated input.
     *
     * @param userDTO registration request containing credentials and metadata
     * @return newly created user DTO
     */
    UserDTO registerUser(@Valid RegisterUserRequestDTO userDTO);

    /**
     * Update an existing user's profile.
     *
     * @param userDTO the updated user information
     */
    void updateUser(UserDTO userDTO);

    /**
     * Delete a user by ID.
     *
     * @param userId the ID of the user to delete
     */
    void deleteUser(Long userId);

    /**
     * Authenticate a user using username and password.
     *
     * @param request login request with credentials
     * @return authenticated user object, or null if authentication fails
     */
    AuthenticatedUserDTO authenticateUser(LoginRequestDTO request);

    /**
     * Retrieve detailed authenticated user data by user ID.
     *
     * @param userId the user identifier
     * @return authenticated user DTO including roles and status
     */
    AuthenticatedUserDTO getAuthenticatedUser(Long userId);

    /**
     * Update a user's status by ID.
     *
     * @param userId the ID of the user
     * @param request status update request with new status and optional location
     */
    void updateUserStatus(Long userId, UserStatusUpdateRequestDTO request);

    /**
     * Update a user's status with a pre-fetched user entity.
     *
     * @param user the user to update
     * @param request status update request with new status and optional location
     */
    void updateUserStatus(User user, UserStatusUpdateRequestDTO request);

    /**
     * Update a user's role.
     *
     * @param user the user whose role should be changed
     * @param role the new role to assign
     */
    void updateUserRole(User user, UserRole role);

    /**
     * Retrieve all roles assigned to a user.
     *
     * @param userId the user ID
     * @return list of roles associated with the user
     */
    List<UserRole> getUserRoles(Long userId);

}
