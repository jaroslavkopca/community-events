package cvut.fel.cz.gateway.controller;

import cvut.fel.cz.gateway.component.SseTopicBroadcaster;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@RequestMapping("/api/sse/user")
public class UserSseController {

    private final SseTopicBroadcaster broadcaster;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Object>> stream(@RequestParam String topic) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMapMany(auth -> {
                    String expectedSuffix = ((JwtAuthenticationToken) auth).getToken().getClaim("userId").toString();
                    if (!topic.endsWith("/" + expectedSuffix)) {
                        return Flux.error(new AccessDeniedException("Forbidden SSE topic"));
                    }

                    return broadcaster.subscribe(topic)
                            .map(data -> ServerSentEvent.builder(data).event("update").build());
                });
    }


}
