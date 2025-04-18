package cz.cvut.fel.infrastructure.request.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends ServiceHttpException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }

    public UnauthorizedException(String message, Exception exception) {
        super(message, HttpStatus.UNAUTHORIZED, exception);
    }

}
