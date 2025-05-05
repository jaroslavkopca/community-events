package cz.cvut.fel.infrastructure.request.response;

import cz.cvut.fel.infrastructure.request.auth.InternalTokenProvider;
import jakarta.annotation.Resource;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * Wrap service logic in a consistent {@link ServiceResponse} format with automatic error handling,
 * logging, and trace ID injection.
 */
@Component
@Slf4j
public class RequestHandler {

    @Resource
    private InternalTokenProvider tokenProvider;

    private static final String TRACE_ID_KEY = "traceId";
    private static final boolean INCLUDE_STACKTRACE = true;

    /**
     * Handles a request that returns a value.
     */
    public <T> RequestExecution<T> handle(Supplier<T> logic) {
        String traceId = getOrCreateTraceId();
        String source = tokenProvider.getClientId();
        return new RequestExecution<>(logic, source, traceId, INCLUDE_STACKTRACE);
    }

    /**
     * Handles a request that performs an action and returns nothing (void).
     */
    public RequestExecution<Void> handleVoid(Runnable action) {
        return handle(() -> {
            action.run();
            return null;
        });
    }

    private String getOrCreateTraceId() {
        return Optional.ofNullable(MDC.get(TRACE_ID_KEY))
                .orElseGet(() -> {
                    String newId = UUID.randomUUID().toString();
                    MDC.put(TRACE_ID_KEY, newId);
                    return newId;
                });
    }
}
