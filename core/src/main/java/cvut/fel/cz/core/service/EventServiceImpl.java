package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.EventMapper;
import cvut.fel.cz.core.mapper.RequestMapper;
import cvut.fel.cz.core.model.Event;
import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.EventCategory;
import cvut.fel.cz.core.model.enums.EventStatus;
import cvut.fel.cz.core.model.enums.EventVisibility;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.EventRepository;
import cvut.fel.cz.core.repository.UserRepository;
import cvut.fel.cz.core.service.security.PermissionChecker;
import cz.cvut.fel.infrastructure.dto.kafka.events.EventCreatedEvent;
import cz.cvut.fel.infrastructure.dto.kafka.events.EventDeletedEvent;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.request.EventCreateRequest;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import cz.cvut.fel.infrastructure.request.exception.UnauthorizedException;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EventServiceImpl implements EventService {

    @Resource
    private UserService userService;
    @Resource
    private EventRepository eventRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private RequestService requestService;
    @Resource
    private EventMapper eventMapper;
    @Resource
    private SecureKafkaTemplate secureKafkaTemplate;
    @Resource
    private PermissionChecker permissionChecker;
    @Autowired
    private RequestMapper requestMapper;

    @Override
    @Transactional
    public EventDTO createEvent(EventCreateRequest req) {
        User organizer = getCurrentUser();
        permissionChecker.requireRole(UserRole.USER);
        if (UserStatus.valueOf(SecurityUtils.getStatus()) == UserStatus.ORGANIZING || UserStatus.valueOf(SecurityUtils.getStatus()) == UserStatus.PARTICIPATING) {
            throw new ServiceHttpException("User cannot be organizing or participating event.", HttpStatus.BAD_REQUEST);
        }

        EventCategory category = parseCategory(req.getEventCategory());
        EventVisibility visibility = parseVisibility(req.getEventVisibility());

        Event event = new Event();
        event.setTitle(req.getTitle());
        event.setDescription(req.getDescription());
        event.setCategory(category);
        event.setLocation(new Location(req.getLatitude(), req.getLongitude()));
        event.setEventStatus(EventStatus.CREATED);
        event.setEventVisibility(visibility);
        event.setParticipants(new ArrayList<>());
        event.setOrganizer(organizer);
        eventRepository.save(event);

        userService.updateUserStatus(organizer, new UserStatusUpdateRequestDTO(UserStatus.ORGANIZING.name(),
                event.getLocation().getLatitude(), event.getLocation().getLongitude()));
        userService.updateUserRole(organizer, UserRole.ORGANIZER);

        secureKafkaTemplate.send("event-created", new EventCreatedEvent(eventMapper.toDTO(event)));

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
    @Transactional
    public void deleteEvent(Long eventId) {
        User organizer = userRepository.findByIdForUpdate(getCurrentUser().getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        if (!organizer.getOrganizedEvent().getId().equals(eventId) || !permissionChecker.requireRole(UserRole.ORGANIZER)) {
            throw new UnauthorizedException("User is not organizing this event.");
        }

        organizer.setOrganizedEvent(null);
        userService.updateUserStatus(organizer, new UserStatusUpdateRequestDTO(UserStatus.ONLINE.name(),
                event.getLocation().getLatitude(), event.getLocation().getLongitude()));
        userService.updateUserRole(organizer, UserRole.USER);

        event.getParticipants().forEach(participant -> {
            userService.updateUserStatus(participant, new UserStatusUpdateRequestDTO(UserStatus.ONLINE.name(),
                    null, null));
        });

        eventRepository.delete(event);

        secureKafkaTemplate.send("event-deleted",
                new EventDeletedEvent(EventDTO.builder()
                        .id(eventId)
                        .status(EventStatus.DELETED.name())
                        .build()));
    }

    @Override
    public EventDTO getOrganizedEvent(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.NOT_FOUND));

        permissionChecker.requireRole(UserRole.ORGANIZER);

        if (user.getOrganizedEvent() == null) {
            throw new ServiceHttpException("No event is being organized by this user", HttpStatus.NOT_FOUND);
        }

        return eventMapper.toDTO(user.getOrganizedEvent());
    }

    @Override
    @Transactional
    public void addParticipant(Long eventId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ServiceHttpException("User not found", HttpStatus.NOT_FOUND));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ServiceHttpException("Event not found", HttpStatus.NOT_FOUND));

        if (event.getParticipants().stream().anyMatch(p -> p.getId().equals(userId))) {
            throw new ServiceHttpException("User is already a participant", HttpStatus.BAD_REQUEST);
        }

        event.getParticipants().add(user);
        eventRepository.save(event);

        userService.updateUserStatus(user,
                new UserStatusUpdateRequestDTO(UserStatus.PARTICIPATING.name(), event.getLocation().getLatitude(),
                        event.getLocation().getLongitude()));
    }

    private User getCurrentUser() {
        return Optional.ofNullable(SecurityUtils.getUserId())
                .flatMap(userRepository::findById)
                .orElseThrow(() -> new IllegalStateException("User must be logged in."));
    }

    private EventCategory parseCategory(String categoryStr) {
        try {
            return EventCategory.valueOf(categoryStr);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ServiceHttpException("Invalid event category.", HttpStatus.BAD_REQUEST);
        }
    }

    private EventVisibility parseVisibility(String visibilityStr) {
        try {
            return EventVisibility.valueOf(
                    Optional.ofNullable(visibilityStr).orElse("PUBLIC")
            );
        } catch (IllegalArgumentException e) {
            throw new ServiceHttpException("Invalid event visibility.", HttpStatus.BAD_REQUEST);
        }
    }

}
