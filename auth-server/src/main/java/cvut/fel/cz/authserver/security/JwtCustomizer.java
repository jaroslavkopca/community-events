package cvut.fel.cz.authserver.security;

import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

@Component
public class JwtCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

//    @Override
//    public void customize(JwtEncodingContext context) {
//        if ("access_token".equals(context.getTokenType().getValue())) {
//            Authentication principal = context.getPrincipal();
//
//            if (principal.getPrincipal() instanceof UserDetails userDetails) {
//                context.getClaims().claim("username", userDetails.getUsername());
//                context.getClaims().claim("roles", userDetails.getAuthorities().stream()
//                        .map(GrantedAuthority::getAuthority)
//                        .collect(Collectors.toList()));
//            }
//            context.getClaims().claim("scope", context.getAuthorizedScopes());
//        }
//    }

    @Override
    public void customize(JwtEncodingContext context) {
        if ("access_token".equals(context.getTokenType().getValue())) {

        }
        context.getClaims().claim("scope", context.getAuthorizedScopes());
    }

}

