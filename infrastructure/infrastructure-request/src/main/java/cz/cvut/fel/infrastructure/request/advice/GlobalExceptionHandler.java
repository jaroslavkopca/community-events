package cz.cvut.fel.infrastructure.request.advice;

import cz.cvut.fel.infrastructure.request.response.MessageType;
import cz.cvut.fel.infrastructure.request.response.ServiceMessage;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ServiceResponse<Void> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("Validation failed: {}", ex.getMessage());

        List<ServiceMessage> messages = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> ServiceMessage.of(
                        "validation." + fieldError.getField(),
                        fieldError.getDefaultMessage(),
                        MessageType.VALIDATION))
                .collect(Collectors.toList());

        return buildErrorResponse("validation.error", HttpStatus.BAD_REQUEST, messages);
    }

    @ExceptionHandler(BindException.class)
    public ServiceResponse<Void> handleBindException(BindException ex) {
        log.warn("Binding failed: {}", ex.getMessage());

        List<ServiceMessage> messages = ex.getFieldErrors().stream()
                .map(fieldError -> ServiceMessage.of(
                        "binding." + fieldError.getField(),
                        fieldError.getDefaultMessage(),
                        MessageType.VALIDATION))
                .collect(Collectors.toList());

        return buildErrorResponse("binding.error", HttpStatus.BAD_REQUEST, messages);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ServiceResponse<Void> handleConstraintViolation(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());

        List<ServiceMessage> messages = ex.getConstraintViolations().stream()
                .map(violation -> ServiceMessage.of(
                        "constraint." + violation.getPropertyPath(),
                        violation.getMessage(),
                        MessageType.VALIDATION))
                .collect(Collectors.toList());

        return buildErrorResponse("constraint.error", HttpStatus.BAD_REQUEST, messages);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ServiceResponse<Void> handleBadJson(HttpMessageNotReadableException ex) {
        log.warn("Invalid JSON or unreadable body: {}", ex.getMessage());

        ServiceMessage msg = ServiceMessage.of("json.parse.error", MessageType.VALIDATION);
        return buildErrorResponse("json.parse.error", HttpStatus.BAD_REQUEST, List.of(msg));
    }

    @ExceptionHandler(Exception.class)
    public ServiceResponse<Void> handleGeneric(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);

        ServiceMessage msg = ServiceMessage.of("internal.server.error", MessageType.SYSTEM);
        return buildErrorResponse("internal.server.error", HttpStatus.INTERNAL_SERVER_ERROR, List.of(msg));
    }

    private ServiceResponse<Void> buildErrorResponse(String code, HttpStatus status, List<ServiceMessage> messages) {
        return ServiceResponse.<Void>builder()
                .success(false)
                .code(code)
                .httpStatus(status.value())
                .source("global-exception-handler")
                .payload(null)
                .messages(messages)
                .build();
    }

}
