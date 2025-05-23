package cvut.fel.cz.map.controller;

import cvut.fel.cz.map.store.MapStore;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.function.Function;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/visibility")
public class VisibilityUpdateController {

    @Resource
    private MapStore store;

    @Resource
    private RequestHandler requestHandler;

    @PostMapping("/user")
    public ServiceResponse<?> updateUser(@RequestBody UserDTO user) {
        return requestHandler.handleVoid(() -> store.updateUser(user))
                .error("")
                .success("", Function.identity());
    }

    @PostMapping("/event")
    public ServiceResponse<?> updateEvent(@RequestBody EventDTO event) {
        return requestHandler.handleVoid(() -> store.updateEvent(event))
                .error("")
                .success("", Function.identity());
    }

}
