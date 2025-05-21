package cvut.fel.cz.core.service;

import cvut.fel.cz.core.mapper.RequestMapper;
import cvut.fel.cz.core.model.Event;
import cvut.fel.cz.core.model.Request;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.model.enums.RequestType;
import cvut.fel.cz.core.model.enums.UserRole;
import cvut.fel.cz.core.model.enums.UserStatus;
import cvut.fel.cz.core.repository.EventRepository;
import cvut.fel.cz.core.repository.RequestRepository;
import cvut.fel.cz.core.repository.UserRepository;
import cz.cvut.fel.infrastructure.dto.kafka.events.RequestStatusUpdateEvent;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import jakarta.annotation.Resource;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@Transactional
public class RequestServiceImpl implements RequestService {

    @Resource
    private RequestRepository requestRepository;
    @Resource
    private EventRepository eventRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private RequestMapper requestMapper;
    @Resource
    private SecureKafkaTemplate secureKafkaTemplate;

    @Override
    public RequestDTO applyRequest(Long userId, Long eventId) {
        Event event = getEventById(eventId);
        User user = getUserById(userId);

        if (event.getOrganizer().getId().equals(user.getId()) ||
                event.getParticipants().stream().anyMatch(p -> p.getId().equals(user.getId()))) {
            throw new IllegalStateException("request.not.allowed");
        }

        if (UserStatus.valueOf(SecurityUtils.getStatus()) != UserStatus.PUBLIC) {
            throw new IllegalStateException("request.not.public");
        }

        if (requestRepository.existsByRequester_IdAndRecipient_IdAndEvent_Id(userId, event.getOrganizer().getId(), eventId)) {
            throw new IllegalStateException("request.duplicate");
        }

        Request request = createRequest(user, event.getOrganizer(), event, RequestType.APPLICATION);
        return saveAndDispatch(request);
    }

    @Override
    public RequestDTO inviteRequest(Long targetUserId) {
        Long organizerId = SecurityUtils.getUserId();

        User organizer = getUserById(organizerId);
        User user = getUserById(targetUserId);
        Event event = (Event) eventRepository.findByOrganizerId(organizerId)
                .orElseThrow(() -> new EntityNotFoundException("event.not.found"));

        if (requestRepository.existsByRequester_IdAndRecipient_IdAndEvent_Id(event.getOrganizer().getId(), targetUserId, event.getId())) {
            throw new IllegalStateException("request.duplicate");
        }

        if (organizer.getStatus() != UserStatus.ORGANIZING) {
            throw new IllegalStateException("request.target.not.organizing");
        }

        if (user.getStatus() != UserStatus.PUBLIC) {
            throw new IllegalStateException("request.target.not.public");
        }

        Request request = createRequest(organizer, user, event, RequestType.INVITATION);
        return saveAndDispatch(request);
    }

    public List<RequestDTO> getUserRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("user.not.found"));
        List<Request> requests;

        if (user.getRoles().contains(UserRole.ORGANIZER)) {
            requests = requestRepository.findAllByRequesterId(userId).stream()
                    .filter(r -> r.getEvent().getOrganizer().getId().equals(userId))
                    .filter(r -> isRelevantStatus(r.getStatus()))
                    .toList();
        } else {
            List<Request> sent = requestRepository.findAllByRequesterId(userId).stream()
                    .filter(r -> isRelevantStatus(r.getStatus()))
                    .toList();
            List<Request> received = requestRepository.findAllByRecipientId(userId).stream()
                    .filter(r -> isRelevantStatus(r.getStatus()))
                    .toList();
            requests = Stream.concat(sent.stream(), received.stream()).toList();
        }

        return requestMapper.toDTOList(requests);
    }

    public List<RequestDTO> getEventRequests(Long eventId) {
        return requestRepository.findAllByEventId(eventId).stream()
                .map(requestMapper::toDTO)
                .toList();
    }

    @Override
    public RequestDTO updateRequestStatus(Long requestId, RequestStatus status) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("request.not.found"));

        request.setStatus(status);
        return requestMapper.toDTO(requestRepository.save(request));
    }

    @Override
    public RequestDTO cancelRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("request.not.found"));

        Long userId = SecurityUtils.getUserId();
        if (!request.getRequester().getId().equals(userId)) {
            throw new IllegalStateException("request.cancel.not.allowed");
        }

        return modifyRequestStatus(request, RequestStatus.CANCELLED);
    }

    public RequestDTO acceptRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("request.not.found"));

        Long userId = SecurityUtils.getUserId();
        if (!request.getRecipient().getId().equals(userId)) {
            throw new IllegalStateException("request.accept.not.allowed");
        }

        return modifyRequestStatus(request, RequestStatus.ACCEPTED);
    }

    public RequestDTO declineRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("request.not.found"));

        Long userId = SecurityUtils.getUserId();
        if (!request.getRecipient().getId().equals(userId)) {
            throw new IllegalStateException("request.decline.not.allowed");
        }

        return modifyRequestStatus(request, RequestStatus.DENIED);
    }

    public RequestDTO expireRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("request.not.found"));
        return modifyRequestStatus(request, RequestStatus.EXPIRED);
    }

    @Override
    public void deleteRequest(Long requestId) {
        requestRepository.deleteById(requestId);
    }

    private RequestDTO saveAndDispatch(Request request) {
        Request savedRequest = requestRepository.save(request);
        RequestDTO dto = requestMapper.toDTO(savedRequest);

        try {
            secureKafkaTemplate.send("request-created", dto);
        } catch (Exception e) {
            log.warn("Kafka event publish failed for request-created: {}", dto.getId(), e);
        }

        return dto;
    }

    private RequestDTO modifyRequestStatus(Request request, RequestStatus status) {
        RequestDTO dto = requestMapper.toDTO(requestRepository.save(request));

        try {
            secureKafkaTemplate.send("request-modify-status", new RequestStatusUpdateEvent(dto, status.toString()));
        } catch (Exception e) {
            log.warn("Kafka event publish failed for request-created: {}", dto.getId(), e);
        }

        return dto;
    }

    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("user.not.found"));
    }

    private Event getEventById(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("event.not.found"));
    }

    private boolean isRelevantStatus(RequestStatus status) {
        return status == RequestStatus.PENDING ||
                status == RequestStatus.DENIED ||
                status == RequestStatus.CANCELLED ||
                status == RequestStatus.ACCEPTED;
    }

    private Request createRequest(User requester, User recipient, Event event, RequestType type) {
        Request request = new Request();
        request.setRequester(requester);
        request.setRecipient(recipient);
        request.setEvent(event);
        request.setStatus(RequestStatus.CREATED);
        request.setType(type);
        request.setCreatedAt(LocalDateTime.now());
        return request;
    }
}
