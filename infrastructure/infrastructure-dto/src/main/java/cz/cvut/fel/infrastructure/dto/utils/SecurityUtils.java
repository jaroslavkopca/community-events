package cz.cvut.fel.infrastructure.dto.utils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility class for extracting authentication details from the SecurityContext
 * populated by JwtClaimAuthenticationFilter.
 */
public class SecurityUtils {

    private static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private static Map<String, Object> getDetailsMap() {
        Authentication auth = getAuthentication();
        if (auth != null && auth.getDetails() instanceof Map<?, ?> detailsMap) {
            //noinspection unchecked
            return (Map<String, Object>) detailsMap;
        }
        return Collections.emptyMap();
    }

    /**
     * Return the user ID if authenticated as user, or null for services.
     */
    public static Long getUserId() {
        Authentication auth = getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long userId) {
            return userId;
        }
        return null;
    }

    /**
     * Return the service name if authenticated as service, or null for users.
     */
    public static String getServiceName() {
        Authentication auth = getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof String serviceName) {
            return serviceName;
        }
        return null;
    }

    /**
     * Return the username if available (user tokens only).
     */
    public static String getUsername() {
        return (String) getDetailsMap().get("username");
    }

    /**
     * Return the user status (e.g. ONLINE, OFFLINE) if available.
     */
    public static String getStatus() {
        return (String) getDetailsMap().get("status");
    }

    /**
     * Return true if the current request is from an internal service.
     */
    public static boolean isInternalRequest() {
        return getServiceName() != null;
    }

    /**
     * Return a list of granted roles or scopes.
     */
    public static List<String> getAuthorities() {
        Authentication auth = getAuthentication();
        if (auth == null) return List.of();
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }

    /**
     * Return true if current user has the given role (e.g. "ADMIN").
     */
    public static boolean hasRole(String role) {
        return getAuthorities().contains("ROLE_" + role.toUpperCase());
    }

    /**
     * Return true if current service has the given scope (e.g. "internal").
     */
    public static boolean hasScope(String scope) {
        return getAuthorities().contains("SCOPE_" + scope.toLowerCase());
    }
}
