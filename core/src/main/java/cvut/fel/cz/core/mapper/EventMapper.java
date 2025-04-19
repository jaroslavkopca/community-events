package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.model.AbstractUser;
import cvut.fel.cz.core.model.Event;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;


// TODO Needs rework.
@Component
public class EventMapper extends GenericMapper<Event, EventDTO> {

    @Resource
    private ModelMapper modelMapper;

    public EventDTO toDTO(Event event) {
        EventDTO eventDTO = super.toDTO(event, EventDTO.class);

        eventDTO.setStatus(event.getEventStatus().toString());

        eventDTO.setLatitude(event.getLocation().getLatitude());
        eventDTO.setLongitude(event.getLocation().getLongitude());

        if (event.getOrganizer() != null) {
            eventDTO.setOrganizerId(event.getOrganizer().getId());
        }
        if (event.getEventCategory() != null) {
            eventDTO.setEventCategory(String.valueOf(event.getEventCategory()));
        }
        if (event.getParticipants() != null) {
            eventDTO.setParticipantIds(event.getParticipants().stream()
                    .map(AbstractUser::getId)
                    .collect(Collectors.toList()));
        }

        return eventDTO;
    }

    public Event toEntity(EventDTO dto) {
        return super.toEntity(dto, Event.class);
    }

    public List<EventDTO> toDTOList(List<Event> eventList) {
        return eventList.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<Event> toEntityList(List<EventDTO> dtoList) {
        return dtoList.stream()
                .map(dto -> toEntity(dto, Event.class))
                .collect(Collectors.toList());
    }
}
