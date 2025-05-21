package cvut.fel.cz.gateway.controller;

import cvut.fel.cz.gateway.component.SseTopicBroadcaster;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@Slf4j
@RequestMapping("/api/sse/request")
public class RequestSseController {

    @Resource
    private SseTopicBroadcaster broadcaster;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Object>> stream(@RequestParam String topic) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMapMany(auth -> {
                    String userId = ((JwtAuthenticationToken) auth).getToken().getClaim("userId").toString();
                    if (!topic.endsWith("/" + userId)) {
                        log.warn("[SSE] Forbidden subscription attempt to topic '{}' by user '{}'", topic, userId);
                        return Flux.error(new AccessDeniedException("Forbidden SSE topic"));
                    }

                    log.info("[SSE] User '{}' subscribed to topic '{}'", userId, topic);
                    return broadcaster.subscribe(topic)
                            .map(data -> ServerSentEvent.builder()
                                    .event("update")
                                    .data(data != null ? data : "null")
                                    .build());
                });
    }

}
