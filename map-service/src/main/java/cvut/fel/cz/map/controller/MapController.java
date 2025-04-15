package cvut.fel.cz.map.controller;

import cvut.fel.cz.map.service.MapService;
import cz.cvut.fel.infrastructure.SSE.SseEmitterPool;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.function.Function;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping
public class MapController {

    @Resource
    private MapService mapService;

    @Resource
    private RequestHandler requestHandler;

    @Resource
    private SseEmitterPool emitterPool;

    @GetMapping("/nearby-users")
    public ServiceResponse<List<UserDTO>> getNearbyUsers(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "10") double radiusKm
    ) {
        return requestHandler
                .handle(() -> mapService.getNearbyUsers(lat, lng, radiusKm))
                .error("map.users.fetch.failure")
                .success("map.users.fetch.success", Function.identity());
    }

    @GetMapping("/nearby-events")
    public ServiceResponse<List<EventDTO>> getNearbyVisibleEvents(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "10") double radiusKm
    ) {
        return requestHandler
                .handle(() -> mapService.getNearbyEvents(lat, lng, radiusKm))
                .error("map.visible.events.fetch.failure")
                .success("map.visible.events.fetch.success", Function.identity());
    }

    @GetMapping("/updates/stream")
    public SseEmitter streamUpdates(@RequestParam String topic) {
        return emitterPool.subscribe(topic);
    }

}
