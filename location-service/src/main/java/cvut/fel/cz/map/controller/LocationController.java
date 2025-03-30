package cvut.fel.cz.map.controller;

import cvut.fel.cz.map.service.LocationService;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.request.http.RestClient;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("")
public class LocationController {

    @Resource
    private LocationService locationService;
    @Resource
    private RestClient restClient;
    @Resource
    private RequestHandler requestHandler;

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

    @GetMapping("/nearby")
    public ServiceResponse<?> getNearbyEvents(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "10") double radiusKm
    ) {
        List<EventDTO> allEvents = restClient.getList("/api/core/events", EventDTO.class).getData();

        return requestHandler.handle("FETCH_NEARBY_EVENTS", () -> {
            return allEvents.stream()
                    .filter(event -> {
                        if (event.getLatitude() == null || event.getLongitude() == null) return false;
                        double distance = locationService.haversine(lat, lng, event.getLatitude(), event.getLongitude());
                        return distance <= radiusKm;
                    })
                    .toList();
        });
    }

}
