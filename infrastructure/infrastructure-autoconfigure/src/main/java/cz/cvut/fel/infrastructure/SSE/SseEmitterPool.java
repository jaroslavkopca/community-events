package cz.cvut.fel.infrastructure.SSE;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class SseEmitterPool {

    private final Map<String, Map<String, SseEmitter>> topicEmitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String topic) {
        String id = UUID.randomUUID().toString();
        SseEmitter emitter = new SseEmitter(0L);

        topicEmitters
                .computeIfAbsent(topic, k -> new ConcurrentHashMap<>())
                .put(id, emitter);

        emitter.onCompletion(() -> remove(topic, id));
        emitter.onTimeout(() -> remove(topic, id));
        emitter.onError(e -> remove(topic, id));

        return emitter;
    }

    public void send(String topic, Object data) {
        Map<String, SseEmitter> emitters = new ConcurrentHashMap<>(topicEmitters.getOrDefault(topic, Map.of()));

        emitters.forEach((id, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name("update").data(data));
            } catch (IOException | IllegalStateException e) {
                emitter.completeWithError(e);
                remove(topic, id);
            }
        });
    }

    private void remove(String topic, String id) {
        Map<String, SseEmitter> emitters = topicEmitters.get(topic);
        if (emitters != null) {
            emitters.remove(id);
            if (emitters.isEmpty()) {
                topicEmitters.remove(topic);
            }
        }
    }

    @PostConstruct
    public void startHeartbeat() {
        ScheduledExecutorService heartbeat = Executors.newSingleThreadScheduledExecutor();
        heartbeat.scheduleAtFixedRate(() -> send("heartbeat", ": ping\n\n"), 0, 15, TimeUnit.SECONDS);
    }

}
