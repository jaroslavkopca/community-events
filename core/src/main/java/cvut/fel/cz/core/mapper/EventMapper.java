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

    @Override
    public EventDTO toDTO(Event entity, Class<EventDTO> dtoClass) {
        EventDTO eventDTO = super.toDTO(entity, dtoClass);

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

    @Override
    public Event toEntity(EventDTO dto, Class<Event> entityClass) {
        Event event = super.toEntity(dto, entityClass);
        return event;
    }

    @Override
    public List<EventDTO> toDTOList(List<Event> entityList, Class<EventDTO> dtoClass) {
        return entityList.stream()
                .map(entity -> toDTO(entity, dtoClass))
                .collect(Collectors.toList());
    }

    @Override
    public List<Event> toEntityList(List<EventDTO> dtoList, Class<Event> entityClass) {
        return dtoList.stream()
                .map(dto -> toEntity(dto, entityClass))
                .collect(Collectors.toList());
    }
}
