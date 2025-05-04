package cz.cvut.fel.infrastructure.dto.utils;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Utility class for extracting authentication details from the SecurityContext.
 */
public class SecurityUtils {

    /**
     * Return the username.
     */
    public static String getUsername() {
        Jwt jwt = getJwt();
        return jwt != null ? getJwt().getClaim("username") : null;
    }

    /**
     * Return the user ID from the "user_id" claim, if present.
     */
    public static Long getUserId() {
        Jwt jwt = getJwt();
        return jwt != null ? jwt.getClaim("userId") : null;
    }

    /**
     * Return the list of roles
     */
    public static List<String> getRoles() {
        Jwt jwt = getJwt();
        if (jwt != null && jwt.hasClaim("roles")) {
            return jwt.getClaimAsStringList("roles");
        }
        Authentication auth = getAuthentication();
        if (auth != null) {
            return auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Return true if the current user has the given role.
     */
    public static boolean hasRole(String role) {
        return getRoles().contains(role);
    }

    private static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private static Jwt getJwt() {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
            return (Jwt) authentication.getPrincipal();
        }
        return null;
    }

    public static boolean isInternalRequest() {
        Authentication auth = getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("SCOPE_internal"));
    }

}
