package cz.cvut.fel.orchestrator.orchestrators.request;

import cz.cvut.fel.infrastructure.dto.kafka.message.UpdateMessage;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.dto.request.ChatRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RequestStatusUpdateDTO;
import cz.cvut.fel.infrastructure.dto.request.UserStatusUpdateRequestDTO;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

@Component
public class RequestOrchestratorHandler {

    @Resource
    private RestClientFactory restClient;
    @Resource
    private SecureKafkaTemplate secureKafkaTemplate;

    private final ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

    public RequestOrchestratorHandler() {
        scheduler.setPoolSize(1);
        scheduler.initialize();
    }

    public void handleRequestCreated(RequestDTO dto) {
        initializeChat(dto);
        handleRequestStatusModify(dto, "PENDING");
    }

    public void handleRequestStatusModify(RequestDTO dto, String status) {
        updateRequestStatus(dto.getId(), status);
        switch (status) {
            case "PENDING" -> {
                // No action needed
            }
            case "ACCEPTED" -> {
                addUserToEvent(dto);
            }
            case "DENIED" -> {
                deactivateChat(dto);
            }
            case "CANCELLED" -> {
                deactivateChat(dto);
                scheduler.schedule(() -> handleRequestStatusModify(dto, "EXPIRED"),
                        java.util.Date.from(java.time.Instant.now().plus(Duration.ofSeconds(5))));
            }
            case "EXPIRED" -> {
                deleteRequest(dto.getId());
            }
        }

        dto.setStatus(status);
        broadcastRequestUpdate(dto);
    }

    private void initializeChat(RequestDTO dto) {
        ChatRequestDTO chatRequest = new ChatRequestDTO();
        chatRequest.setEventId(dto.getEventId());
        chatRequest.setUserIds(List.of(dto.getRequesterId(), dto.getRecipientId()));

        ServiceResponse<Void> response = restClient.post("/api/chat", chatRequest, Void.class);
        if (!response.isSuccess()) {
            throw new IllegalStateException("Failed to initialize chat for request");
        }
    }

    private void addUserToEvent(RequestDTO dto) {
        if (dto == null || dto.getEventId() == null || dto.getType() == null) {
            throw new IllegalArgumentException("Invalid request data");
        }

        Long userId = switch (dto.getType()) {
            case "INVITATION" -> dto.getRecipientId();
            case "APPLICATION" -> dto.getRequesterId();
            default -> throw new IllegalArgumentException("Unsupported request type: " + dto.getType());
        };

        if (userId == null) {
            throw new IllegalArgumentException("User ID could not be determined");
        }

        String url = String.format("/api/core/events/%d/participants/%d", dto.getEventId(), userId);
        ServiceResponse<Void> response = restClient.patch(url, null, Void.class);

        if (!response.isSuccess()) {
            throw new IllegalStateException(String.format("Failed to add user %d to event %d", userId, dto.getEventId())
            );
        }
    }

    private void updateUserStatus(Long userId, String status) {
        UserStatusUpdateRequestDTO statusUpdate = new UserStatusUpdateRequestDTO();
        statusUpdate.setStatus(status);

        ServiceResponse<Void> response = restClient.patch(
                "/api/core/users/" + userId + "/status",
                statusUpdate,
                Void.class
        );

        if (!response.isSuccess()) {
            throw new IllegalStateException("Failed to update user status to " + status);
        }
    }

    private void updateRequestStatus(Long requestId, String status) {
        RequestStatusUpdateDTO updateDTO = new RequestStatusUpdateDTO();
        updateDTO.setRequestId(requestId);
        updateDTO.setStatus(status);

        ServiceResponse<Void> response = restClient.patch(
                "/api/core/requests/" + requestId + "/status",
                updateDTO,
                Void.class
        );

        if (!response.isSuccess()) {
            throw new IllegalStateException("Failed to update request status to " + status);
        }
    }

    private void deleteRequest(Long requestId) {
        restClient.delete("/api/core/requests/" + requestId);
    }

    private void deactivateChat(RequestDTO dto) {
        restClient.patch("/api/chat/deactivate", dto, Void.class);
    }

    private void broadcastRequestUpdate(RequestDTO dto) {
        UpdateMessage message = new UpdateMessage(
                "REQUEST",
                "request/update/" + dto.getRequesterId(),
                Map.of("request", dto)
        );
        secureKafkaTemplate.send("community-events.request-updates", message);

        UpdateMessage recipientMessage = new UpdateMessage(
                "REQUEST",
                "request/update/" + dto.getRecipientId(),
                Map.of("request", dto)
        );
        secureKafkaTemplate.send("community-events.request-updates", recipientMessage);
    }
}
