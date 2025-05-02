package cvut.fel.cz.gateway.component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class SseTopicBroadcaster {

    private static final Logger log = LoggerFactory.getLogger(SseTopicBroadcaster.class);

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
                key -> Sinks.many().replay().latest()
        );
        return sink.asFlux().mergeWith(Flux.never());
    }

}
