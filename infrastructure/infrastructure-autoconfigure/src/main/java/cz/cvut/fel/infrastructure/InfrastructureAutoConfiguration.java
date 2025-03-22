package cz.cvut.fel.infrastructure;

import cz.cvut.fel.infrastructure.auth.InternalTokenProvider;
import cz.cvut.fel.infrastructure.http.RestClientFactory;
import cz.cvut.fel.infrastructure.security.JwtAuthenticationConverterConfig;
import cz.cvut.fel.infrastructure.security.ServletSecurityConfig;
import cz.cvut.fel.infrastructure.security.WebFluxSecurityConfig;
import cz.cvut.fel.infrastructure.utils.UtilsConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({ ServletSecurityConfig.class, WebFluxSecurityConfig.class, JwtAuthenticationConverterConfig.class, RestClientFactory.class, InternalTokenProvider.class, UtilsConfig.class })
public class InfrastructureAutoConfiguration {
}
