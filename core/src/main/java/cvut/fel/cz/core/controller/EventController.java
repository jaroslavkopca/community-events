package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.DTO.EventDTO;
import cvut.fel.cz.core.service.EventService;
import cz.cvut.fel.infrastructure.http.RestClientFactory;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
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
        String url = "http://localhost:8085/api/location/test";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        ResponseEntity<String> response = restClientFactory.get(url, ParameterizedTypeReference.forType(String.class));

        return ResponseEntity.ok(Map.of(
                "status", response.getStatusCode(),
                "body", response.getBody()
        ));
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
