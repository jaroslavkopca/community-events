package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.EventMapper;
import cvut.fel.cz.core.model.Event;
import cvut.fel.cz.core.repository.EventRepository;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EventServiceImpl implements EventService {

    @Resource
    private EventRepository eventRepository;
    @Resource
    private EventMapper eventMapper;

    @Override
    public EventDTO createEvent(EventDTO eventDTO) {
        Event event = eventMapper.toEntity(eventDTO);
        eventRepository.save(event);
        return eventMapper.toDTO(event);
    }

    @Override
    public EventDTO getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return eventMapper.toDTO(event);
    }

    @Override
    public List<EventDTO> getAllEvents() {
        return eventMapper.toDTOList(eventRepository.findAll());
    }

    @Override
    public void updateEvent(EventDTO eventDTO) {
        Event existingEvent = eventRepository.findById(eventDTO.getId())
                .orElseThrow(() -> new RuntimeException("Event not found"));
        eventRepository.save(eventMapper.toEntity(eventDTO));
    }

    @Override
    public void deleteEvent(EventDTO eventDTO) {
        eventRepository.deleteById(eventDTO.getId());
    }

}
