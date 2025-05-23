package cvut.fel.cz.gateway.component;

import cz.cvut.fel.infrastructure.dto.kafka.message.UpdateMessage;
import jakarta.annotation.Resource;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Listen to Kafka topics and broadcast incoming update messages via SSE.
 *
 * <p>This component acts as a bridge between Kafka-based microservice events
 * and WebFlux SSE streams served by the gateway.</p>
 */
@Component
public class ClientUpdateListener {

    @Resource
    private SseTopicBroadcaster broadcaster;

    @KafkaListener(topics = "community-events.client-updates", groupId = "gateway")
    public void handleUserUpdate(UpdateMessage message) {
        String topic = message.topic();
        Object payload = message.payload();
        broadcaster.emit(topic, payload);
    }

    @KafkaListener(topics = "community-events.request-updates", groupId = "gateway")
    public void handleRequestUpdate(UpdateMessage message) {
        String topic = message.topic();
        Object payload = message.payload();
        broadcaster.emit(topic, payload);
    }

    @KafkaListener(topics = "community-events.map-updates", groupId = "gateway")
    public void handleMapUpdate(UpdateMessage message) {
        String topic = message.topic();
        Object payload = message.payload();
        broadcaster.emit(topic, payload);
    }

}
