package cvut.fel.cz.core.service;

import cvut.fel.cz.core.DTO.EventDTO;
import java.util.List;

public interface EventService {

    EventDTO createEvent(EventDTO eventDTO);
    EventDTO getEventById(Long eventId);
    List<EventDTO> getAllEvents();
    void updateEvent(EventDTO eventDTO);
    void deleteEvent(Long eventId);

}
