package cz.cvut.fel.infrastructure.security;

import java.util.HashSet;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Define a custom {@link JwtAuthenticationConverter} that extracts authorities
 * from both `roles` and `scope` claims.
 */
@Configuration
public class JwtAuthenticationConverterConfig {

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        return new JwtAuthenticationConverter() {{
            setJwtGrantedAuthoritiesConverter(jwt -> {
                var scopeConverter = new JwtGrantedAuthoritiesConverter();
                scopeConverter.setAuthoritiesClaimName("scope");
                scopeConverter.setAuthorityPrefix("SCOPE_");

                var roleConverter = new JwtGrantedAuthoritiesConverter();
                roleConverter.setAuthoritiesClaimName("roles");
                roleConverter.setAuthorityPrefix("ROLE_");

                var scopeAuth = scopeConverter.convert(jwt);
                var roleAuth = roleConverter.convert(jwt);

                var all = new HashSet<GrantedAuthority>();
                if (!scopeAuth.isEmpty()) all.addAll(scopeAuth);
                if (!roleAuth.isEmpty()) all.addAll(roleAuth);
                return all;
            });
        }};
    }

}
