package cz.cvut.fel.orchestrator.orchestrators.request;

import cz.cvut.fel.infrastructure.dto.kafka.events.RequestStatusUpdateEvent;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RequestOrchestrator {

    @Resource
    private RequestOrchestratorHandler requestOrchestratorHandler;

    @KafkaListener(topics = "request-created", groupId = "saga")
    public void handleRequestCreated(RequestDTO requestDTO) {
        requestOrchestratorHandler.handleRequestCreated(requestDTO);
    }

    @KafkaListener(topics = "request-modify-status", groupId = "saga")
    public void handleStatusUpdate(RequestStatusUpdateEvent request) {
        requestOrchestratorHandler.handleRequestStatusModify(request.requestDTO(), request.status());
    }
}
