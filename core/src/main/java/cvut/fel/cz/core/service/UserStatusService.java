package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.User;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;

/**
 * Defines operations related to updating user statuses.
 * Handles transitions between various user statuses like PUBLIC, ORGANIZING, and OFFLINE.
 */
public interface UserStatusService {

    /**
     * Update the status of a user, apply necessary role or state changes, and emit events.
     *
     * @param user  the user whose status is being updated
     * @param request the status update request containing the new status and optional location
     */
    void updateUserStatus(User user, UserStatusUpdateRequestDTO request);

}
