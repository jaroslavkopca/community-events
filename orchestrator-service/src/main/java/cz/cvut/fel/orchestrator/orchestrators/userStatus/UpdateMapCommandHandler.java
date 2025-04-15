package cz.cvut.fel.orchestrator.orchestrators.userStatus;

import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Recover;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateMapCommandHandler {

    private final RestClientFactory restClient;

    @KafkaListener(topics = "update-map-command", groupId = "orchestrator")
//    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void handleUpdateMap(UserStatusUpdatedEvent event) {
        ServiceResponse<Void> response = restClient.post("/api/map/visibility/user", event.userDTO(), Void.class);
        log.info("✅ Map updated for user {}: {}", event.userDTO().getId(), response.getHttpStatus());
    }

    @Recover
    public void recoverMap(Exception e, UserStatusUpdatedEvent event) {
        log.error("❌ Map update failed for user {} after retries: {}", event.userDTO().getId(), e.getMessage());
        // Optionally emit "update-map-failed" or compensation command
    }

}
