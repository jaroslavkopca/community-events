package cz.cvut.fel.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Register shared utility beans for application-wide use.
 */
@Configuration
public class UtilsConfig {

    /**
     * Register a singleton {@link RestTemplate} bean for HTTP requests.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}
