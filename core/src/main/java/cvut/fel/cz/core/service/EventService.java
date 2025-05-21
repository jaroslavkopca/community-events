package cvut.fel.cz.core.service;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.request.EventCreateRequest;
import java.util.List;

public interface EventService {

    EventDTO createEvent(EventCreateRequest req);
    EventDTO getEventById(Long eventId);
    List<EventDTO> getAllEvents();
    void updateEvent(EventDTO eventDTO);
    void deleteEvent(Long eventId);
    EventDTO getOrganizedEvent(Long userId);

    void addParticipant(Long eventId, Long userId);
}
