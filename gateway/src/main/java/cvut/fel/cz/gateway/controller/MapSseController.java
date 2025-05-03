package cvut.fel.cz.gateway.controller;

import cvut.fel.cz.gateway.component.SseTopicBroadcaster;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@Slf4j
@RequestMapping("/api/sse/map")
public class MapSseController {

    @Resource
    private SseTopicBroadcaster broadcaster;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Object>> stream(@RequestParam String topic) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMapMany(auth -> {
                    log.info("[SSE] Map stream subscribed to topic '{}'", topic);
                    return broadcaster.subscribe(topic)
                            .map(data -> ServerSentEvent.builder()
                                    .event("update")
                                    .data(data != null ? data : "null")
                                    .build());
                });
    }

}
