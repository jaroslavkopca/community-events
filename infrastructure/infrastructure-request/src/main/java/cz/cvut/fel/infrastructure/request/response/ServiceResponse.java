package cz.cvut.fel.infrastructure.request.response;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Clean and flat generic response wrapper.
 * Use ResponseEntity wrapping explicitly from the controller.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponse<T> {

    private boolean success;
    private String code;
    private int httpStatus;
    private String source;
    private T payload;
    private List<ServiceMessage> messages = new ArrayList<>();

    public static <T> ServiceResponse<T> ok(T payload, String code, String source) {
        return ServiceResponse.<T>builder()
                .success(true)
                .code(code)
                .httpStatus(HttpStatus.OK.value())
                .source(source)
                .payload(payload)
                .messages(List.of(ServiceMessage.of(code, MessageType.SUCCESS)))
                .build();
    }

    public static <R> ServiceResponse<R> error(String errorCode, String source, ServiceMessage message, HttpStatus status) {
        return ServiceResponse.<R>builder()
                .success(false)
                .code(errorCode)
                .httpStatus(status.value())
                .source(source)
                .payload(null)
                .messages(List.of(message))
                .build();
    }

}
