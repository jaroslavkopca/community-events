package cz.cvut.fel.infrastructure.resource.server.config;

import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Auto-configure security settings for traditional Servlet-based applications.
 */
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableWebSecurity
@EnableMethodSecurity
public class ServletSecurityConfig {

    @Resource
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    /**
     * Create a servlet-based security filter chain using JWT tokens.
     * Permit `/auth/login` and secure all other routes.
     * Delegate authority conversion to the injected {@link JwtAuthenticationConverter}.
     *
     * @param http Spring Security HTTP builder
     * @return the configured filter chain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/custom/login").permitAll()
                        .requestMatchers("/custom/register").permitAll()
                        .requestMatchers("/token/refresh").permitAll()
                        .requestMatchers("/ws/**").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtClaimAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
