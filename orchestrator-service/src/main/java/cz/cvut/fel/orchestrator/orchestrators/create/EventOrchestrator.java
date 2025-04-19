package cz.cvut.fel.orchestrator.orchestrators.create;

import cz.cvut.fel.infrastructure.dto.kafka.events.EventCreatedEvent;
import cz.cvut.fel.infrastructure.dto.kafka.events.EventDeletedEvent;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EventOrchestrator {

    @Resource
    private RestClientFactory restClient;

    @KafkaListener(topics = "event-created", groupId = "orchestrator")
    public void handleEventCreated(EventCreatedEvent event) {
        ServiceResponse<Void> response = restClient.post("/api/map/visibility/event", event.eventDTO(), Void.class);
        log.info("Event visibility sent to map-service: {} ({})", event.eventDTO().getId(), response.getHttpStatus());
    }

    @KafkaListener(topics = "event-deleted", groupId = "orchestrator")
    public void handleEventDeleted(EventDeletedEvent event) {
        ServiceResponse<Void> response = restClient.post("/api/map/visibility/event", event.eventDTO(), Void.class);
        log.info("Event visibility sent to map-service: {} ({})", event.eventDTO().getId(), response.getHttpStatus());
    }

}
