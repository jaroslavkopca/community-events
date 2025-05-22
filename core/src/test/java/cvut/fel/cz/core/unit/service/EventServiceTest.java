package cvut.fel.cz.core.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.core.mapper.EventMapper;
import cvut.fel.cz.core.model.Event;
import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.EventRepository;
import cvut.fel.cz.core.repository.UserRepository;
import cvut.fel.cz.core.service.EventServiceImpl;
import cvut.fel.cz.core.service.UserService;
import cvut.fel.cz.core.service.security.PermissionChecker;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.request.EventCreateRequest;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

class EventServiceTest {

    @InjectMocks
    private EventServiceImpl eventService;

    @Mock private EventRepository eventRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserService userService;
    @Mock private SecureKafkaTemplate kafkaTemplate;
    @Mock private PermissionChecker permissionChecker;
    @Mock private EventMapper eventMapper;

    private User mockUser;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("tester");
    }

    @Test
    void createEvent_shouldReturnEventDTO_whenValidRequest() {
        // Given
        EventCreateRequest request = new EventCreateRequest("Party", "Test", 50.0, 14.4,"PARTY", "PUBLIC");
        Event event = new Event();
        event.setTitle("Party");
        event.setLocation(new Location(50.0, 14.4));
        EventDTO eventDTO = new EventDTO();
        eventDTO.setTitle("Party");

        // Mocks
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getStatus).thenReturn(UserStatus.ONLINE.name());
            securityUtilsMock.when(SecurityUtils::getUserId).thenReturn(mockUser.getId());

            when(userRepository.findById(mockUser.getId())).thenReturn(Optional.of(mockUser));
            when(eventMapper.toDTO(any(Event.class))).thenReturn(eventDTO);

            // When
            EventDTO result = eventService.createEvent(request);

            // Then
            assertThat(result.getTitle()).isEqualTo("Party");
            verify(eventRepository).save(any(Event.class));
            verify(userService).updateUserStatus(eq(mockUser), any(UserStatusUpdateRequestDTO.class));
            verify(userService).updateUserRole(eq(mockUser), eq(UserRole.ORGANIZER));
        }
    }

    @Test
    void createEvent_shouldThrow_whenUserStatusInvalid() {
        // Given
        EventCreateRequest request = new EventCreateRequest("Party", "Test", 50.0, 14.4,"PARTY", "PUBLIC");

        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getStatus).thenReturn(UserStatus.ORGANIZING.name());
            securityUtilsMock.when(SecurityUtils::getUserId).thenReturn(mockUser.getId());

            when(userRepository.findById(mockUser.getId())).thenReturn(Optional.of(mockUser));

            // When + Then
            assertThatThrownBy(() -> eventService.createEvent(request))
                    .isInstanceOf(ServiceHttpException.class)
                    .hasMessageContaining("User cannot be organizing");
        }
    }

    @Test
    void getEventById_shouldReturnEventDTO_whenEventExists() {
        // Given
        Event event = new Event();
        event.setId(10L);
        EventDTO eventDTO = new EventDTO();
        eventDTO.setId(10L);

        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        when(eventMapper.toDTO(event)).thenReturn(eventDTO);

        // When
        EventDTO result = eventService.getEventById(10L);

        // Then
        assertThat(result.getId()).isEqualTo(10L);
    }

    @Test
    void getEventById_shouldThrow_whenEventMissing() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.getEventById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Event not found");
    }

    @Test
    void deleteEvent_shouldDeleteAndSendKafka_whenAuthorized() {
        // Arrange
        Event event = new Event();
        event.setId(1L);
        event.setLocation(new Location(50.0, 14.4));
        event.setParticipants(new ArrayList<>());

        mockUser.setId(1L);
        mockUser.setOrganizedEvent(event);

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getUserId).thenReturn(1L);

            when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
            when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(mockUser));

            when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
            when(permissionChecker.requireRole(UserRole.ORGANIZER)).thenReturn(true);

            // Act
            eventService.deleteEvent(1L);

            // Assert
            verify(userService).updateUserStatus(eq(mockUser), any(UserStatusUpdateRequestDTO.class));
            verify(userService).updateUserRole(mockUser, UserRole.USER);
            verify(eventRepository).delete(event);
            verify(kafkaTemplate).send(eq("event-deleted"), any());
        }
    }

    @Test
    void deleteEvent_shouldThrow_whenNotOrganizer() {
        Event event = new Event();
        event.setId(2L);
        mockUser.setOrganizedEvent(null); // user is not organizer

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getUserId).thenReturn(mockUser.getId());

            when(userRepository.findByIdForUpdate(mockUser.getId())).thenReturn(Optional.of(mockUser));
            when(eventRepository.findById(event.getId())).thenReturn(Optional.of(event));
            when(permissionChecker.requireRole(UserRole.ORGANIZER)).thenReturn(true);

            // Then
            assertThatThrownBy(() -> eventService.deleteEvent(event.getId()))
                    .isInstanceOf(RuntimeException.class);
        }
    }

    @Test
    void getOrganizedEvent_shouldReturnEvent_whenValid() {
        Event event = new Event();
        event.setId(123L);
        mockUser.setOrganizedEvent(event);

        EventDTO eventDTO = new EventDTO();
        eventDTO.setId(123L);

        when(userRepository.findById(mockUser.getId())).thenReturn(Optional.of(mockUser));
        when(permissionChecker.requireRole(UserRole.ORGANIZER)).thenReturn(true);
        when(eventMapper.toDTO(event)).thenReturn(eventDTO);

        EventDTO result = eventService.getOrganizedEvent(mockUser.getId());

        assertThat(result.getId()).isEqualTo(123L);
    }

    @Test
    void getOrganizedEvent_shouldThrow_whenNoEvent() {
        mockUser.setOrganizedEvent(null);

        when(userRepository.findById(mockUser.getId())).thenReturn(Optional.of(mockUser));
        when(permissionChecker.requireRole(UserRole.ORGANIZER)).thenReturn(true);

        assertThatThrownBy(() -> eventService.getOrganizedEvent(mockUser.getId()))
                .isInstanceOf(ServiceHttpException.class)
                .hasMessageContaining("No event is being organized");
    }


    @Test
    void addParticipant_shouldAddUser_whenValid() {
        Event event = new Event();
        event.setId(1L);
        event.setLocation(new Location(50.0, 14.4));
        event.setParticipants(new ArrayList<>());

        User participant = new User();
        participant.setId(99L);

        when(userRepository.findById(99L)).thenReturn(Optional.of(participant));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // When
        eventService.addParticipant(1L, 99L);

        // Then
        assertThat(event.getParticipants()).contains(participant);
        verify(userService).updateUserStatus(eq(participant), any());
    }

    @Test
    void addParticipant_shouldThrow_whenAlreadyParticipant() {
        User user = new User();
        user.setId(2L);

        Event event = new Event();
        event.setId(1L);
        event.setParticipants(List.of(user));

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> eventService.addParticipant(1L, 2L))
                .isInstanceOf(ServiceHttpException.class)
                .hasMessageContaining("already a participant");
    }









}
