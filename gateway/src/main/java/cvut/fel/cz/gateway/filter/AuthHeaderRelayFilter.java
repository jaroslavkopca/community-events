//package cvut.fel.cz.gateway.filter;
//
//import org.springframework.cloud.gateway.filter.GatewayFilterChain;
//import org.springframework.cloud.gateway.filter.GlobalFilter;
//import org.springframework.http.server.reactive.ServerHttpRequest;
//import org.springframework.security.core.context.ReactiveSecurityContextHolder;
//import org.springframework.security.core.context.SecurityContext;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//@Component
//public class AuthHeaderRelayFilter implements GlobalFilter {
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//        return ReactiveSecurityContextHolder.getContext()
//                .map(SecurityContext::getAuthentication)
//                .flatMap(auth -> {
//                    ServerHttpRequest.Builder mutated = exchange.getRequest().mutate();
//
//                    if (auth instanceof JwtAuthenticationToken jwtAuth) {
//                        Jwt jwt = jwtAuth.getToken();
//
//                        if (jwt.hasClaim("userId")) {
//                            mutated.header("X-UserId", jwt.getClaim("userId").toString());
//                            mutated.header("X-Username", jwt.getClaimAsString("username"));
//                            mutated.header("X-Roles", String.join(",", jwt.getClaimAsStringList("roles")));
//                            mutated.header("X-Status", jwt.getClaimAsString("status"));
//                        } else {
//                            mutated.header("X-Service", jwt.getSubject());
//                            mutated.header("X-Scopes", String.join(",", jwt.getClaimAsStringList("scope")));
//                        }
//                    }
//
//                    return chain.filter(exchange.mutate().request(mutated.build()).build());
//                })
//                .switchIfEmpty(chain.filter(exchange));
//    }
//}
