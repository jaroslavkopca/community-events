package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.service.EventService;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.request.EventCreateRequest;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.function.Function;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/events")
public class EventController {

    @Resource
    private EventService eventService;
    @Resource
    private RequestHandler requestHandler;

    @PostMapping
    public ServiceResponse<EventDTO> createEvent(
            @RequestBody @Valid EventCreateRequest request) {
        return requestHandler.handle(() -> eventService.createEvent(request))
                .error("event.create.failure")
                .success("event.create.success", Function.identity());
    }

    @GetMapping("/{id}")
    public ServiceResponse<EventDTO> getEventById(@PathVariable Long id) {
        return requestHandler.handle(() -> eventService.getEventById(id))
                .error("event.request.failure")
                .success("event.request.success", Function.identity());
    }

    @GetMapping
    public ServiceResponse<List<EventDTO>> getAllEvents() {
        return requestHandler.handle(() -> eventService.getAllEvents())
                .error("event.list.failure")
                .success("event.list.success", Function.identity());
    }

    @PatchMapping
    public ServiceResponse<Void> updateEvent(@RequestBody EventDTO dto) {
        return requestHandler.handleVoid(() -> eventService.updateEvent(dto))
                .error("event.update.failure")
                .success("event.update.success", Function.identity());
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    @DeleteMapping("/{id}")
    public ServiceResponse<Void> deleteEvent(@PathVariable Long id) {
        return requestHandler.handleVoid(() -> eventService.deleteEvent(id))
                .error("event.delete.failure")
                .success("event.delete.success", Function.identity());
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    @GetMapping("/organizer")
    public ServiceResponse<EventDTO> getOrganizedEvent() {
        return requestHandler.handle(() -> eventService.getOrganizedEvent(SecurityUtils.getUserId()))
                .error("event.getOrganized.failure")
                .success("event.getOrganized.success", Function.identity());
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PatchMapping("/{eventId}/participants/{userId}")
    public ServiceResponse<Void> addParticipant(@PathVariable Long eventId, @PathVariable Long userId) {
        return requestHandler.handleVoid(() -> eventService.addParticipant(eventId, userId))
                .error("event.addParticipant.failure")
                .success("event.addParticipant.success", Function.identity());
    }

}
