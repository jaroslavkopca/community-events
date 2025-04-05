package cz.cvut.fel.infrastructure.request.response;

import cz.cvut.fel.infrastructure.request.exception.ServiceHttpException;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
@RequiredArgsConstructor
public class RequestExecution<T> {

    private final Supplier<T> logic;
    private final String source;
    private final String traceId;
    private final boolean includeStackTrace;

    private Throwable caughtException;
    private T result;
    private String errorCode;
    private String successCode;

    /**
     * Defines error code to use if exception is caught.
     */
    public RequestExecution<T> error(String errorCode) {
        this.errorCode = errorCode;
        return this;
    }

    /**
     * Defines success code and result transformer.
     */
    public <R> ServiceResponse<R> success(String successCode, Function<T, R> transformer) {
        this.successCode = successCode;

        try {
            result = logic.get();
            R payload = transformer.apply(result);
            return ServiceResponse.ok(payload, successCode, source);

        } catch (Throwable ex) {
            this.caughtException = ex;
            log.error("[{}] [{}] Failure in service: {}", traceId, errorCode, ex.getMessage(), ex);

            HttpStatus status = ex instanceof ServiceHttpException she
                    ? she.getStatus() : HttpStatus.INTERNAL_SERVER_ERROR;

            ServiceMessage message = ServiceMessage.of(errorCode, MessageType.ERROR);
            if (includeStackTrace) {
                message.setMessage(message.getMessage());
            }

            return ServiceResponse.error(errorCode, source, message, status);
        }
    }

}
