package cz.cvut.fel.infrastructure;

import cz.cvut.fel.infrastructure.security.JwtAuthenticationConverterConfig;
import cz.cvut.fel.infrastructure.security.ServletSecurityConfig;
import cz.cvut.fel.infrastructure.security.WebFluxSecurityConfig;
import cz.cvut.fel.infrastructure.utils.UtilsConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({ ServletSecurityConfig.class, WebFluxSecurityConfig.class, UtilsConfig.class, JwtAuthenticationConverterConfig.class })
public class InfrastructureAutoConfiguration {
}
