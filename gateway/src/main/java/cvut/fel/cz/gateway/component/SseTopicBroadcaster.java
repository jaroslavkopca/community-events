package cvut.fel.cz.gateway.component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
@Slf4j
public class SseTopicBroadcaster {

    private final Map<String, Sinks.Many<Object>> topicSinkMap = new ConcurrentHashMap<>();

    public void emit(String topic, Object payload) {
        Sinks.Many<Object> sink = topicSinkMap.computeIfAbsent(
                topic,
                key -> Sinks.many().multicast().onBackpressureBuffer()
        );
        try {
            sink.tryEmitNext(payload);
            log.info("[SSE] Emitted to topic '{}': {}", topic, payload);
        } catch (Exception e) {
            log.warn("[SSE] Failed to emit to topic '{}': {}", topic, e.getMessage());
        }
    }

    public Flux<Object> subscribe(String topic) {
        Sinks.Many<Object> sink = topicSinkMap.computeIfAbsent(
                topic,
                key -> Sinks.many().multicast().onBackpressureBuffer()
        );
        return sink.asFlux();
    }

}
