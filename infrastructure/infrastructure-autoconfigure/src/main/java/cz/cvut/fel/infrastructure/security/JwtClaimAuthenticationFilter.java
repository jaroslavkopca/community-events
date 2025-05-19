//package cz.cvut.fel.infrastructure.security;
//
//import com.nimbusds.jwt.JWTClaimsSet;
//import com.nimbusds.jwt.SignedJWT;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.io.IOException;
//import java.util.Collections;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.web.filter.OncePerRequestFilter;
//
///**
// * Manually parses JWT claims without validating the signature.
// * Supports both user tokens and internal service-to-service tokens.
// */
//public class JwtClaimAuthenticationFilter extends OncePerRequestFilter {
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//            HttpServletResponse response,
//            FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String authHeader = request.getHeader("Authorization");
//
//        if (authHeader != null && authHeader.startsWith("Bearer ")) {
//            String token = authHeader.substring(7);
//
//            try {
//                SignedJWT jwt = SignedJWT.parse(token);
//                JWTClaimsSet claims = jwt.getJWTClaimsSet();
//
//                String subject = claims.getSubject(); // could be userId or service name
//                List<String> roles = claims.getStringListClaim("roles");
//                List<String> scopes = claims.getStringListClaim("scope");
//
//                List<SimpleGrantedAuthority> authorities = authoritiesFromClaims(roles, scopes);
//
//                UsernamePasswordAuthenticationToken auth;
//
//                if (roles != null && subject != null) {
//                    // 🧍 User token
//                    Long userId = Long.parseLong(subject);
//                    String username = claims.getStringClaim("username");
//                    String status = claims.getStringClaim("status");
//
//                    auth = new UsernamePasswordAuthenticationToken(userId, null, authorities);
//                    auth.setDetails(Map.of("username", username, "status", status));
//
//                } else if (scopes != null && subject != null) {
//                    // 🤖 Internal service token
//                    auth = new UsernamePasswordAuthenticationToken(subject, null, authorities);
//                } else {
//                    throw new RuntimeException("Unsupported JWT structure");
//                }
//
//                SecurityContextHolder.getContext().setAuthentication(auth);
//
//            } catch (Exception e) {
//                logger.warn("Invalid JWT, skipping auth context setup: {}");
//            }
//        }
//
//        filterChain.doFilter(request, response);
//    }
//
//    private List<SimpleGrantedAuthority> authoritiesFromClaims(List<String> roles, List<String> scopes) {
//        if (roles != null && !roles.isEmpty()) {
//            return roles.stream()
//                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.trim()))
//                    .collect(Collectors.toList());
//        }
//        if (scopes != null && !scopes.isEmpty()) {
//            return scopes.stream()
//                    .map(scope -> new SimpleGrantedAuthority("SCOPE_" + scope.trim()))
//                    .collect(Collectors.toList());
//        }
//        return Collections.emptyList();
//    }
//}
