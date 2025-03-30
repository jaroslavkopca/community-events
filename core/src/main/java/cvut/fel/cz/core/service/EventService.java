package cvut.fel.cz.core.service;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import java.util.List;

public interface EventService {

    EventDTO createEvent(EventDTO eventDTO);
    EventDTO getEventById(Long eventId);
    List<EventDTO> getAllEvents();
    void updateEvent(EventDTO eventDTO);
    void deleteEvent(EventDTO eventDTO);

}
