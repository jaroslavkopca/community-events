package cz.cvut.fel.infrastructure.request.response;

import cz.cvut.fel.infrastructure.request.auth.InternalTokenProvider;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * Wrap service logic in a consistent {@link ServiceResponse} format with automatic error handling,
 * logging, and trace ID injection.
 */
@Slf4j
@Component
public class RequestHandler {

    @Resource
    private InternalTokenProvider tokenProvider;

    private static final String TRACE_ID_KEY = "traceId";
    private static final boolean INCLUDE_STACKTRACE = true;

    /**
     * Execute synchronous logic wrapped in a standard response.
     *
     * @param mainCode identifier for the logic (used for tracing/logging)
     * @param logic supplier of the logic to execute
     * @return a success or error {@link ServiceResponse}
     */
    public <T> ServiceResponse<T> handle(String mainCode, Supplier<T> logic) {
        String traceId = getOrCreateTraceId();
        String sender = tokenProvider.getClientId();

        long start = System.currentTimeMillis();
        try {
            T result = logic.get();

            return ServiceResponse.<T>builder()
                    .success(true)
                    .mainCode(mainCode)
                    .httpStatus(200)
                    .sender(sender)
                    .data(result)
                    .messages(
                            List.of(ServiceMessage.of("OK", "Executed successfully", MessageType.INFO))
                    )
                    .build();

        } catch (Exception ex) {
            log.error("[{}] Request failed in service: {}", traceId, sender, ex);

            ServiceMessage msg = ServiceMessage.of(
                    "EXCEPTION",
                    ex.getMessage(),
                    MessageType.ERROR
            );
            if (INCLUDE_STACKTRACE) {
                msg.setMessage(msg.getMessage() + " | Trace: " + getStackTrace(ex));
            }

            return ServiceResponse.<T>builder()
                    .success(false)
                    .mainCode("FAILURE_" + sender.toUpperCase())
                    .httpStatus(500)
                    .sender(sender)
                    .messages(List.of(msg))
                    .build();

        } finally {
            long duration = System.currentTimeMillis() - start;
            log.info("[{}] Handler finished in {}ms (from {})", traceId, duration, sender);
        }
    }

    /**
     * Execute synchronous logic that returns no value, wrapped in a standard {@link ServiceResponse}.
     * @param mainCode identifier for the logic.
     * @param logic runnable logic to execute
     * @return a success or error {@link ServiceResponse} with {@code null} data
     */
    public ServiceResponse<Void> handleVoid(String mainCode, Runnable logic) {
        return handle(mainCode, () -> {
            logic.run();
            return null;
        });
    }

    /**
     * Execute logic asynchronously with response wrapping.
     *
     * @param mainCode identifier for the logic
     * @param logic supplier to be run in a background thread
     * @return future holding a {@link ServiceResponse}
     */
    public <T> CompletableFuture<ServiceResponse<T>> handleAsync(String mainCode, Supplier<T> logic) {
        return CompletableFuture.supplyAsync(() -> handle(mainCode, logic));
    }

    /**
     * Return a standard 202 Accepted response.
     */
    public <T> ServiceResponse<T> accepted() {
        String traceId = getOrCreateTraceId();
        String sender = tokenProvider.getClientId();

        ServiceResponse<T> response = ServiceResponse.<T>ok(null, null, sender);
        response.addMessage(ServiceMessage.of("ACCEPTED", "Request accepted and is being processed", MessageType.INFO));
        return response;
    }

    private String getOrCreateTraceId() {
        String traceId = MDC.get(TRACE_ID_KEY);
        if (traceId == null) {
            traceId = UUID.randomUUID().toString();
            MDC.put(TRACE_ID_KEY, traceId);
        }
        return traceId;
    }

    private String getStackTrace(Throwable t) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement e : t.getStackTrace()) {
            sb.append(e.toString()).append("\n");
        }
        return sb.toString();
    }

}
