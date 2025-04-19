package cz.cvut.fel.orchestrator.orchestrators.userStatus;

import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserStatusOrchestrator {

    @Resource(name = "secureKafkaTemplate")
    private SecureKafkaTemplate kafkaTemplate;

    @KafkaListener(topics = "update-map-user", groupId = "orchestrator")
    public void handleUserStatusUpdated(UserStatusUpdatedEvent event) {
        log.info("Received user status update: {}", event);

        kafkaTemplate.send("update-map-command", event);
    }

}
