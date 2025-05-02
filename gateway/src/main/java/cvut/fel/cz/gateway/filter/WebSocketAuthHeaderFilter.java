package cvut.fel.cz.gateway.filter;

import java.net.URI;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class WebSocketAuthHeaderFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // Only process WebSocket upgrade requests
        String upgradeHeader = request.getHeaders().getUpgrade();
        if (!"websocket".equalsIgnoreCase(upgradeHeader)) {
            return chain.filter(exchange); // Not a WebSocket request — skip
        }

        String token = request.getQueryParams().getFirst("access_token");
        if (token != null) {
            // Build new URI without access_token
            var originalUri = request.getURI();
            var queryParams = request.getQueryParams().toSingleValueMap();
            queryParams.remove("access_token");

            var cleanUri = new StringBuilder(originalUri.getScheme())
                    .append("://").append(originalUri.getHost());

            if (originalUri.getPort() != -1) {
                cleanUri.append(":").append(originalUri.getPort());
            }

            cleanUri.append(originalUri.getPath());

            if (!queryParams.isEmpty()) {
                cleanUri.append("?");
                cleanUri.append(queryParams.entrySet().stream()
                        .map(entry -> entry.getKey() + "=" + entry.getValue())
                        .reduce((a, b) -> a + "&" + b)
                        .orElse(""));
            }

            ServerHttpRequest mutated = request.mutate()
                    .uri(URI.create(cleanUri.toString()))
                    .header("Authorization", "Bearer " + token)
                    .build();

            return chain.filter(exchange.mutate().request(mutated).build());
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
