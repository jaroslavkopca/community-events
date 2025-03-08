package cvut.fel.cz.core.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration.AccessLevel;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for setting up the ModelMapper bean.
 * <p>
 * ModelMapper is used to map entities to DTOs and vice versa.
 * <p>
 * Configuration:
 * <ul>
 *     <li>Strict matching strategy to avoid incorrect field mapping.</li>
 *     <li>Enables field matching for better control over property mapping.</li>
 *     <li>Sets field access level to PRIVATE to ensure encapsulation.</li>
 * </ul>
 * @see <a href="https://modelmapper.org/user-manual/configuration/">ModelMapper Configuration</a>
 */
@Configuration
public class ModelMapperConfig {

    /**
     * Creates and configures a ModelMapper bean.
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(AccessLevel.PRIVATE);

        return modelMapper;
    }

}
