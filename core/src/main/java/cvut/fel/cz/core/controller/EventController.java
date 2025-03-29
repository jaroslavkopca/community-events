package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.service.EventService;
import cvut.fel.cz.core.service.UserService;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/events")
public class EventController {

    @Resource
    private EventService eventService;

    @Resource
    private RestClientFactory restClientFactory;

    @Resource
    private UserService userService;

    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@RequestBody EventDTO eventDTO) {
        EventDTO createdEvent = eventService.createEvent(eventDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEvent);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<EventDTO>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    @GetMapping("/me")
    public ResponseEntity<?> debugAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        System.out.println("Authenticated user: " + auth.getName());
        System.out.println("Authorities: " + auth.getAuthorities());

        return ResponseEntity.ok(Map.of(
                "user", auth.getName(),
                "roles", auth.getAuthorities()
        ));
    }

    @GetMapping("/debug/location")
    public ResponseEntity<?> debugLocationService() {
        String url = "/api/location/test";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ServiceResponse<String> response = restClientFactory.get(url, String.class);

        return ResponseEntity.ok(Map.of(
                "body", response.getData()
        ));
    }

    @PostMapping("/debug/publish")
    public ResponseEntity<?> debugPublisher() {
        SecurityContextHolder.getContext().getAuthentication();
        UserDTO user = userService.findByUsername(SecurityUtils.getUsername());
        return ResponseEntity.ok("");
    }





    @PutMapping
    public ResponseEntity<Void> updateEvent(@RequestBody EventDTO eventDTO) {
        eventService.updateEvent(eventDTO);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

}
