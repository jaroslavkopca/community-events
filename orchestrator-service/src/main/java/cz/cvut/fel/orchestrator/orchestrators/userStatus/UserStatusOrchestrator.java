package cz.cvut.fel.orchestrator.orchestrators.userStatus;

import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserStatusOrchestrator {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "user-status-updated", groupId = "orchestrator")
    public void handleUserStatusUpdated(UserStatusUpdatedEvent event) {
        log.info("📥 Received user status update: {}", event);

        kafkaTemplate.send("update-map-command", event);
//        kafkaTemplate.send("notify-user-status-command", event);
    }

}
