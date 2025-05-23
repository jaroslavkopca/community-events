package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.enums.RequestStatus;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import java.util.List;

/**
 * Define operations for managing event-related requests between users and organizers.
 *
 * <p>This service supports applying to events, sending invitations, managing statuses,
 * and retrieving or deleting requests.</p>
 */
public interface RequestService {

    /**
     * Send an application request from a user to join an event.
     *
     * @param userId  the ID of the requesting user
     * @param eventId the target event ID
     * @return created request DTO
     */
    RequestDTO applyRequest(Long userId, Long eventId);

    /**
     * Send an invitation request from the organizer to another user.
     *
     * @param targetUserId the ID of the invited user
     * @return created request DTO
     */
    RequestDTO inviteRequest(Long targetUserId);

    /**
     * Retrieve all requests made or received by a user, based on their role.
     *
     * @param userId the user ID
     * @return list of request DTOs
     */
    List<RequestDTO> getUserRequests(Long userId);

    /**
     * Retrieve all requests related to a specific event.
     *
     * @param eventId the event ID
     * @return list of request DTOs
     */
    List<RequestDTO> getEventRequests(Long eventId);

    /**
     * Update the status of a specific request.
     *
     * @param requestId the request ID
     * @param status    the new request status
     * @return updated request DTO
     */
    RequestDTO updateRequestStatus(Long requestId, RequestStatus status);

    /**
     * Cancel a request as the requester.
     *
     * @param requestId the ID of the request to cancel
     * @return updated request DTO with status CANCELLED
     */
    RequestDTO cancelRequest(Long requestId);

    /**
     * Accept a request as the recipient.
     *
     * @param requestId the ID of the request to accept
     * @return updated request DTO with status ACCEPTED
     */
    RequestDTO acceptRequest(Long requestId);

    /**
     * Decline a request as the recipient.
     *
     * @param requestId the ID of the request to decline
     * @return updated request DTO with status DENIED
     */
    RequestDTO declineRequest(Long requestId);

    /**
     * Expire a request due to timeout or inactivity.
     *
     * @param requestId the ID of the request to expire
     * @return updated request DTO with status EXPIRED
     */
    RequestDTO expireRequest(Long requestId);

    /**
     * Permanently delete a request by its ID.
     *
     * @param requestId the ID of the request to delete
     */
    void deleteRequest(Long requestId);

}
