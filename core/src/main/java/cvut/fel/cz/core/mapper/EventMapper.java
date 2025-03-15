package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.DTO.EventDTO;
import cvut.fel.cz.core.model.Event;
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

    public EventDTO toDTO(Event entity) {
        EventDTO eventDTO = super.toDTO(entity, EventDTO.class);

        if (entity.getOrganizer() != null) {
            eventDTO.setOrganizerId(entity.getOrganizer().getId());
        }
        if (entity.getEventCategory() != null) {
            eventDTO.setEventCategoryId(entity.getEventCategory().getId());
        }
        if (entity.getParticipants() != null) {
            eventDTO.setParticipantIds(entity.getParticipants().stream()
                    .map(participant -> participant.getId())
                    .collect(Collectors.toList()));
        }

        return eventDTO;
    }

    public Event toEntity(EventDTO dto) {
        return super.toEntity(dto, Event.class);
    }

    public List<EventDTO> toDTOList(List<Event> entityList) {
        return entityList.stream()
                .map(entity -> toDTO(entity, EventDTO.class))
                .collect(Collectors.toList());
    }

    public List<Event> toEntityList(List<EventDTO> dtoList) {
        return dtoList.stream()
                .map(dto -> toEntity(dto, Event.class))
                .collect(Collectors.toList());
    }
}
