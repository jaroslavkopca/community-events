package cz.cvut.fel.infrastructure.request.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends ServiceHttpException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }

}
