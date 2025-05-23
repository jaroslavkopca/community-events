package cvut.fel.cz.core.service;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.request.EventCreateRequest;
import java.util.List;

/**
 * Define operations for managing events in the system.
 *
 * <p>This service handles event creation, modification, retrieval, deletion,
 * and participant management. Events are created and owned by users with
 * specific roles and statuses.</p>
 */
public interface EventService {

    /**
     * Create a new event and assign it to the current authenticated user.
     *
     * @param req the event creation request
     * @return the created event DTO
     */
    EventDTO createEvent(EventCreateRequest req);

    /**
     * Retrieve a single event by its ID.
     *
     * @param eventId the unique event identifier
     * @return the event DTO
     */
    EventDTO getEventById(Long eventId);

    /**
     * Retrieve all existing events in the system.
     *
     * @return a list of all event DTOs
     */
    List<EventDTO> getAllEvents();

    /**
     * Update an existing event using the provided DTO.
     *
     * @param eventDTO the updated event information
     */
    void updateEvent(EventDTO eventDTO);

    /**
     * Delete an event organized by the current user.
     *
     * <p>This operation also updates the status and role of the organizer and
     * all participants. It emits an event-deleted message via Kafka.</p>
     *
     * @param eventId the ID of the event to delete
     */
    void deleteEvent(Long eventId);

    /**
     * Retrieve the event organized by a specific user.
     *
     * <p>This requires the user to have the ORGANIZER role.</p>
     *
     * @param userId the ID of the user
     * @return the event organized by the user
     */
    EventDTO getOrganizedEvent(Long userId);

    /**
     * Add a user as a participant to the specified event.
     *
     * <p>Also updates the participant's user status to PARTICIPATING.</p>
     *
     * @param eventId the target event ID
     * @param userId the ID of the user to add
     */
    void addParticipant(Long eventId, Long userId);
}
