package cvut.fel.cz.gateway.filter;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class GatewayLoggingFilter implements GlobalFilter {

    private static final Logger log = LoggerFactory.getLogger(GatewayLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();

        return exchange.getPrincipal()
                .map(principal -> Optional.ofNullable(principal.getName()).orElse("anonymous"))
                .defaultIfEmpty("anonymous")
                .flatMap(user -> {
                    log.info("[GATEWAY] → REQUEST_IN {} {} | User: {}", request.getMethod(), request.getURI(), user);
                    log.debug("[GATEWAY] → Headers: {}", request.getHeaders());

                    return chain.filter(exchange)
                            .doOnSuccess(aVoid -> {
                                ServerHttpResponse response = exchange.getResponse();
                                log.info("[GATEWAY] ← RESPONSE_OUT {} {} | Status: {} | Duration: {}ms",
                                        request.getMethod(), request.getURI(), response.getStatusCode(),
                                        System.currentTimeMillis() - startTime);
                            });
                });
    }

}
