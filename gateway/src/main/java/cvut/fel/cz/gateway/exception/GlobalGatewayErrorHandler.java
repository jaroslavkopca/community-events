package cvut.fel.cz.gateway.exception;


import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.DefaultErrorAttributes;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@Component
public class GlobalGatewayErrorHandler extends DefaultErrorAttributes implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        log.error("[GATEWAY] Exception handled: {}", ex.getMessage(), ex);

        HttpStatus status = resolveStatus(ex);
        Map<String, Object> body = Map.of(
                "status", status.value(),
                "message", switch (status) {
                    case SERVICE_UNAVAILABLE -> "Service temporarily unavailable.";
                    case GATEWAY_TIMEOUT -> "Request timed out.";
                    default -> ex.getMessage();
                }
        );

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        var buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(body.toString().getBytes());

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private HttpStatus resolveStatus(Throwable ex) {
        if (ex instanceof java.net.ConnectException) return HttpStatus.SERVICE_UNAVAILABLE;
        if (ex instanceof java.net.SocketTimeoutException) return HttpStatus.GATEWAY_TIMEOUT;
        if (ex instanceof org.springframework.web.server.ServerWebInputException) return HttpStatus.BAD_REQUEST;
        if (ex instanceof org.apache.catalina.connector.ClientAbortException ||
                ex instanceof java.io.IOException) return HttpStatus.NO_CONTENT;

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

}
