package cz.cvut.fel.infrastructure.kafka;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "cz.cvut.fel.infrastructure.kafka")
public class KafkaAutoConfiguration {
}
