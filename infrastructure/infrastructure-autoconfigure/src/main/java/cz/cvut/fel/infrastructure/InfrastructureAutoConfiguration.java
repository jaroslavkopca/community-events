package cz.cvut.fel.infrastructure;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Trigger Spring's component scanning for shared infrastructure beans.
 * <p>
 * This configuration class ensures all beans in the `cz.cvut.fel.infrastructure` package
 * are automatically registered when this module is on the classpath.
 * </p>
 */
@Configuration
@ComponentScan(basePackages = "cz.cvut.fel.infrastructure")
public class InfrastructureAutoConfiguration {
}
