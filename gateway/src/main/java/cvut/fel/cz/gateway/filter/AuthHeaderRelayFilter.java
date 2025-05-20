package cvut.fel.cz.gateway.filter;

import java.util.List;
import java.util.Optional;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthHeaderRelayFilter implements GlobalFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMap(auth -> {
                    if (!(auth instanceof JwtAuthenticationToken jwtAuth)) {
                        return chain.filter(exchange);
                    }

                    Jwt jwt = jwtAuth.getToken();
                    ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate();

                    if (jwt.hasClaim("userId")) {
                        // Client-authenticated (user) token
                        injectUserHeaders(jwt, requestBuilder);
                    } else {
                        // Internal service (client_credentials) token
                        injectServiceHeaders(jwt, requestBuilder);
                    }

                    return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    private void injectUserHeaders(Jwt jwt, ServerHttpRequest.Builder builder) {
        builder.header("X-User-Id", jwt.getClaimAsString("userId"));
        builder.header("X-Username", jwt.getClaimAsString("username"));
        builder.header("X-Roles", String.join(",", getClaimList(jwt, "roles")));
        builder.header("X-Status", jwt.getClaimAsString("status"));
    }

    private void injectServiceHeaders(Jwt jwt, ServerHttpRequest.Builder builder) {
        builder.header("X-Service", jwt.getSubject());
        builder.header("X-Scopes", String.join(",", getClaimList(jwt, "scope")));
    }

    @SuppressWarnings("unchecked")
    private List<String> getClaimList(Jwt jwt, String claimName) {
        return Optional.ofNullable(jwt.getClaimAsStringList(claimName))
                .orElse(List.of());
    }
}
