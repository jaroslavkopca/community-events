package cz.cvut.fel.orchestrator.orchestrators.userStatus;

import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UpdateCommandHandler {

    @Resource
    private RestClientFactory restClient;

    @KafkaListener(topics = "update-map-command", groupId = "orchestrator")
    public void handleUpdateMap(UserStatusUpdatedEvent event) {
        ServiceResponse<Void> response = restClient.post("/api/map/visibility/user", event.userDTO(), Void.class);
        log.info("Map updated for user {}: {}", event.userDTO().getId(), response.getHttpStatus());
    }

}
