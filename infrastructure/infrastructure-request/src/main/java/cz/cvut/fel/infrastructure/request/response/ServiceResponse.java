package cz.cvut.fel.infrastructure.request.response;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard response wrapper for internal service communication.
 * Contains data, status metadata, and optional service messages.
 *
 * @param <T> type of response data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
@Builder
public class ServiceResponse<T> {

    private boolean success;

    private String mainCode;

    private int httpStatus;

    private String sender;

    private T data;

    private List<ServiceMessage> messages = new ArrayList<>();

    public void addMessage(ServiceMessage msg) {
        this.messages.add(msg);
    }

    public void addInfo(String code, String message) {
        this.messages.add(ServiceMessage.of(code, message, MessageType.INFO));
    }

    public void addError(String code, String message) {
        this.messages.add(ServiceMessage.of(code, message, MessageType.ERROR));
        this.success = false;
    }

    public void addWarning(String code, String message) {
        this.messages.add(ServiceMessage.of(code, message, MessageType.WARNING));
    }

    public static <T> ServiceResponse<T> ok(T data, String mainCode, String sender) {
        return ServiceResponse.<T>builder()
                .success(true)
                .mainCode(mainCode)
                .httpStatus(200)
                .sender(sender)
                .data(data)
                .messages(new ArrayList<>())
                .build();
    }

    public static <T> ServiceResponse<T> error(String mainCode, int httpStatus, String message, String sender) {
        return ServiceResponse.<T>builder()
                .success(false)
                .mainCode(mainCode)
                .httpStatus(httpStatus)
                .sender(sender)
                .messages(List.of(ServiceMessage.of(mainCode, message, MessageType.ERROR)))
                .build();
    }

}

