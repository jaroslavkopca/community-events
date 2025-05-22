package cvut.fel.cz.core.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.core.mapper.RequestMapper;
import cvut.fel.cz.core.model.Event;
import cvut.fel.cz.core.model.Request;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.EventRepository;
import cvut.fel.cz.core.repository.RequestRepository;
import cvut.fel.cz.core.repository.UserRepository;
import cvut.fel.cz.core.service.RequestServiceImpl;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;


class RequestServiceTest {

    @InjectMocks
    private RequestServiceImpl requestService;

    @Mock private RequestRepository requestRepository;
    @Mock private EventRepository eventRepository;
    @Mock private UserRepository userRepository;
    @Mock private RequestMapper requestMapper;
    @Mock private SecureKafkaTemplate kafkaTemplate;

    private User requester;
    private User organizer;
    private Event event;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        requester = new User();
        requester.setId(10L);
        requester.setStatus(UserStatus.PUBLIC);
        requester.setRoles(List.of(UserRole.USER));

        organizer = new User();
        organizer.setId(99L);
        organizer.setStatus(UserStatus.ORGANIZING);
        organizer.setRoles(List.of(UserRole.ORGANIZER));

        event = new Event();
        event.setId(1L);
        event.setOrganizer(organizer);
        event.setParticipants(new ArrayList<>());
    }

    @Test
    void applyRequest_shouldCreateRequest_whenValid() {
        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getStatus).thenReturn("PUBLIC");

            when(userRepository.findById(10L)).thenReturn(Optional.of(requester));
            when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
            when(requestRepository.existsByRequester_IdAndRecipient_IdAndEvent_Id(10L, 99L, 1L)).thenReturn(false);

            Request saved = new Request();
            saved.setId(100L);
            RequestDTO dto = new RequestDTO();
            dto.setId(100L);

            when(requestRepository.save(any())).thenReturn(saved);
            when(requestMapper.toDTO(saved)).thenReturn(dto);

            RequestDTO result = requestService.applyRequest(10L, 1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(100L);
            verify(kafkaTemplate).send(eq("request-created"), eq(dto));
        }
    }

    @Test
    void applyRequest_shouldThrow_whenAlreadyParticipant() {
        event.setParticipants(List.of(requester));
        when(userRepository.findById(10L)).thenReturn(Optional.of(requester));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> requestService.applyRequest(10L, 1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("request.not.allowed");
    }

    @Test
    void inviteRequest_shouldCreateInvitation_whenValid() {
        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(99L);

            when(userRepository.findById(99L)).thenReturn(Optional.of(organizer));
            when(userRepository.findById(10L)).thenReturn(Optional.of(requester));
            when(eventRepository.findByOrganizerId(99L)).thenReturn(Optional.of(event));
            when(requestRepository.existsByRequester_IdAndRecipient_IdAndEvent_Id(99L, 10L, 1L)).thenReturn(false);

            Request saved = new Request();
            saved.setId(123L);
            RequestDTO dto = new RequestDTO();
            dto.setId(123L);

            when(requestRepository.save(any())).thenReturn(saved);
            when(requestMapper.toDTO(saved)).thenReturn(dto);

            RequestDTO result = requestService.inviteRequest(10L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(123L);
        }
    }

    @Test
    void getUserRequests_shouldReturnRequests_forRegularUser() {
        requester.setRoles(List.of(UserRole.USER));

        Request req1 = new Request(); req1.setStatus(RequestStatus.PENDING);
        Request req2 = new Request(); req2.setStatus(RequestStatus.DENIED);
        RequestDTO dto1 = new RequestDTO(); dto1.setId(1L);
        RequestDTO dto2 = new RequestDTO(); dto2.setId(2L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(requester));
        when(requestRepository.findAllByRequesterId(10L)).thenReturn(List.of(req1));
        when(requestRepository.findAllByRecipientId(10L)).thenReturn(List.of(req2));
        when(requestMapper.toDTOList(anyList())).thenReturn(List.of(dto1, dto2));

        List<RequestDTO> results = requestService.getUserRequests(10L);

        assertThat(results).hasSize(2);
    }

    @Test
    void getUserRequests_shouldReturnOnlyOwnedRequests_forOrganizer() {
        organizer.setRoles(List.of(UserRole.ORGANIZER));

        Event e = new Event(); e.setOrganizer(organizer);
        Request r = new Request(); r.setEvent(e); r.setStatus(RequestStatus.PENDING);
        when(userRepository.findById(99L)).thenReturn(Optional.of(organizer));
        when(requestRepository.findAllByRequesterId(99L)).thenReturn(List.of(r));
        when(requestMapper.toDTOList(anyList())).thenReturn(List.of(new RequestDTO()));

        List<RequestDTO> result = requestService.getUserRequests(99L);
        assertThat(result).hasSize(1);
    }

    @Test
    void getEventRequests_shouldReturnMappedList() {
        Request r = new Request(); r.setId(1L);
        RequestDTO dto = new RequestDTO(); dto.setId(1L);

        when(requestRepository.findAllByEventId(1L)).thenReturn(List.of(r));
        when(requestMapper.toDTO(r)).thenReturn(dto);

        List<RequestDTO> results = requestService.getEventRequests(1L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void updateRequestStatus_shouldUpdateAndReturnDTO() {
        Request r = new Request(); r.setId(1L);
        RequestDTO dto = new RequestDTO(); dto.setId(1L);

        when(requestRepository.findById(1L)).thenReturn(Optional.of(r));
        when(requestRepository.save(any())).thenReturn(r);
        when(requestMapper.toDTO(r)).thenReturn(dto);

        RequestDTO result = requestService.updateRequestStatus(1L, RequestStatus.ACCEPTED);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void cancelRequest_shouldOnlyAllowRequester() {
        Request r = new Request();
        r.setId(1L);
        r.setRequester(requester);

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(10L);

            when(requestRepository.findById(1L)).thenReturn(Optional.of(r));
            when(requestRepository.save(any())).thenReturn(r);
            when(requestMapper.toDTO(any())).thenReturn(new RequestDTO());

            RequestDTO result = requestService.cancelRequest(1L);
            assertThat(result).isNotNull();
        }
    }

    @Test
    void acceptRequest_shouldOnlyAllowRecipient() {
        Request r = new Request();
        r.setRecipient(organizer);

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(99L);

            when(requestRepository.findById(1L)).thenReturn(Optional.of(r));
            when(requestRepository.save(r)).thenReturn(r);
            when(requestMapper.toDTO(r)).thenReturn(new RequestDTO());

            RequestDTO result = requestService.acceptRequest(1L);
            assertThat(result).isNotNull();
        }
    }

    @Test
    void declineRequest_shouldOnlyAllowRecipient() {
        Request r = new Request();
        r.setRecipient(organizer);

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(99L);

            when(requestRepository.findById(1L)).thenReturn(Optional.of(r));
            when(requestRepository.save(r)).thenReturn(r);
            when(requestMapper.toDTO(r)).thenReturn(new RequestDTO());

            RequestDTO result = requestService.declineRequest(1L);
            assertThat(result).isNotNull();
        }
    }

    @Test
    void expireRequest_shouldUpdateStatus() {
        Request r = new Request();
        r.setId(1L);

        when(requestRepository.findById(1L)).thenReturn(Optional.of(r));
        when(requestRepository.save(r)).thenReturn(r);
        when(requestMapper.toDTO(r)).thenReturn(new RequestDTO());

        RequestDTO result = requestService.expireRequest(1L);
        assertThat(result).isNotNull();
    }

    @Test
    void deleteRequest_shouldDeleteById() {
        requestService.deleteRequest(1L);
        verify(requestRepository).deleteById(1L);
    }

}
