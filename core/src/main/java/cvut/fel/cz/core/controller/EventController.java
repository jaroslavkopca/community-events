package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.service.EventService;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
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
    private RequestHandler requestHandler;

    @PostMapping
    public ServiceResponse<EventDTO> createEvent(@RequestBody EventDTO eventDTO) {
        return requestHandler.handle("CREATE_EVENT", () -> {
            return eventService.createEvent(eventDTO);
        });
    }

    @GetMapping("/{id}")
    public ServiceResponse<EventDTO> getEventById(@PathVariable Long id) {
        return requestHandler.handle("GET_EVENT_BY_ID", () -> {
            return eventService.getEventById(id);
        });
    }

    @GetMapping
    public ServiceResponse<List<EventDTO>> getAllEvents() {
        return requestHandler.handle("GET_ALL_EVENTS", () -> {
            return eventService.getAllEvents();
        });
    }

    @PutMapping
    public ServiceResponse<Void> updateEvent(@RequestBody EventDTO eventDTO) {
        return requestHandler.handleVoid("UPDATE_EVENT", () -> eventService.updateEvent(eventDTO));
    }

    @DeleteMapping
    public ServiceResponse<Void> deleteEvent(@RequestBody EventDTO eventDTO) {
        return requestHandler.handleVoid("DELETE_EVENT", () -> eventService.deleteEvent(eventDTO));
    }

}
