package cvut.fel.cz.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configure route mappings for Spring Cloud Gateway.
 *
 * <p>This configuration defines custom routing for WebSocket endpoints and other paths.</p>
 */
@Configuration
public class RouterConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("chat-ws", r -> r
                        .path("/ws/chat")
                        .uri("http://localhost:8082"))
                .build();
    }

}
