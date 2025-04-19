package cz.cvut.fel.orchestrator.orchestrators.join;

import cz.cvut.fel.infrastructure.dto.kafka.commands.JoinValidateCommand;
import cz.cvut.fel.infrastructure.dto.kafka.events.JoinValidatedEvent;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestValidatedDTO;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import cz.cvut.fel.orchestrator.audit.AuditLogger;
import jakarta.annotation.Resource;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JoinEventCommandHandler {

    @Resource
    private AuditLogger logger;
    @Resource
    private SecureKafkaTemplate secureKafkaTemplate;
    @Resource
    private RestClientFactory restClient;

    @KafkaListener(topics = "join-validate-command", groupId = "orchestrator-service")
    public void onJoinValidateCommand(JoinValidateCommand event) {
        ServiceResponse<JoinEventRequestValidatedDTO> response = restClient.post("/api/core/request/join/validate", event, JoinEventRequestValidatedDTO.class);
        logger.log("VALIDATE_JOIN_EVENT_REQUEST", event.userId(), "Foo");
        secureKafkaTemplate.send("join-validated-event", new JoinValidatedEvent(
                event.userId(),
                event.eventId(),
                response.getPayload().isValidated(),
                Instant.now()
        ));

//        kafkaTemplate.send("add-user-to-chat-command", new AddUserToChatCommand(
//                event.userId(),
//                event.eventId()
//        ));
    }

}
