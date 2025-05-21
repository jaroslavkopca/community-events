package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.enums.RequestStatus;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import java.util.List;

public interface RequestService {

    /**
     * Send an apply request from a user to join a specific event.
     *
     * @param userId  ID of the user applying
     * @param eventId ID of the target event
     * @return created RequestDTO
     */
    RequestDTO applyRequest(Long userId, Long eventId);

    /**
     * Send an invite request from the current organizer to a user.
     *
     * @param targetUserId ID of the user to invite
     * @return created RequestDTO
     */
    RequestDTO inviteRequest(Long targetUserId);

    /**
     * Retrieve all requests made by a user.
     *
     * @param userId ID of the user
     * @return list of RequestDTOs
     */
    List<RequestDTO> getUserRequests(Long userId);

    /**
     * Retrieve all requests associated with a given event.
     *
     * @param eventId ID of the event
     * @return list of RequestDTOs
     */
    List<RequestDTO> getEventRequests(Long eventId);

    /**
     * Update the status of an existing request.
     *
     * @param requestId ID of the request
     * @param status    new status
     * @return updated RequestDTO
     */
    RequestDTO updateRequestStatus(Long requestId, RequestStatus status);

    RequestDTO cancelRequest(Long requestId);
    RequestDTO acceptRequest(Long requestId);
    RequestDTO declineRequest(Long requestId);
    RequestDTO expireRequest(Long requestId);


    void deleteRequest(Long requestId);
}
