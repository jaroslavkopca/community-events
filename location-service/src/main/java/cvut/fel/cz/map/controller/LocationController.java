package cvut.fel.cz.map.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class LocationController {

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @GetMapping
    public ResponseEntity<?> testInternalAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return ResponseEntity.ok(Map.of(
                "message", "Internal call to location service successful!",
                "user", auth.getName(),
                "roles", auth.getAuthorities()
        ));
    }
}
