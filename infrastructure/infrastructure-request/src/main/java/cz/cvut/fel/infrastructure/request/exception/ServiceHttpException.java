package cz.cvut.fel.infrastructure.request.exception;

import org.springframework.http.HttpStatus;

public class ServiceHttpException extends RuntimeException {
    private final HttpStatus status;

    public ServiceHttpException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public ServiceHttpException(String message, HttpStatus status, Exception exception) {
        super(message, exception);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

}
