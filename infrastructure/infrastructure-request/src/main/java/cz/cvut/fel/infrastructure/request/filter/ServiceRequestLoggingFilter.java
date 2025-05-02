package cz.cvut.fel.infrastructure.request.filter;

import static org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type.SERVLET;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Logs HTTP requests and responses.
 * Injects Authorization header if access_token is present in query parameters.
 */
@Component
@ConditionalOnWebApplication(type = SERVLET)
@Order(0) // ensure it runs early in the filter chain
public class ServiceRequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ServiceRequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();
        log.info("[REQUEST] {} {}", method, path);

//        String token = request.getParameter("access_token");
//
//        if (token != null && request.getHeader("Authorization") == null) {
//            log.debug("[FILTER] Injecting access_token as Bearer header");
//            HttpServletRequest wrapped = new HttpServletRequestWrapper(request) {
//                @Override
//                public String getHeader(String name) {
//                    if ("Authorization".equalsIgnoreCase(name)) {
//                        return "Bearer " + token;
//                    }
//                    return super.getHeader(name);
//                }
//            };
//
//            filterChain.doFilter(wrapped, response);
//        } else {
            filterChain.doFilter(request, response);
//        }

        log.info("[RESPONSE] {} → {}", path, response.getStatus());
    }

}
