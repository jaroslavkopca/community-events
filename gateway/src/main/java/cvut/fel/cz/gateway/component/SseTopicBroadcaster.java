package cvut.fel.cz.gateway.component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class SseTopicBroadcaster {

    private final Map<String, Sinks.Many<Object>> topicSinkMap = new ConcurrentHashMap<>();

    public void emit(String topic, Object payload) {
        Sinks.Many<Object> sink = topicSinkMap.computeIfAbsent(
                topic,
                key -> Sinks.many().multicast().onBackpressureBuffer()
        );
        sink.tryEmitNext(payload);
    }

    public Flux<Object> subscribe(String topic) {
        Sinks.Many<Object> sink = topicSinkMap.computeIfAbsent(
                topic,
                key -> Sinks.many().multicast().onBackpressureBuffer()
        );
        return sink.asFlux();
    }

}
