package cvut.fel.cz.map.controller;

import cvut.fel.cz.map.service.LocationService;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.request.http.RestClient;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.function.Function;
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

    @GetMapping("/nearby")
    public ServiceResponse<List<EventDTO>> getNearbyEvents(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "10") double radiusKm
    ) {
        List<EventDTO> allEvents = restClient.getList("/api/core/events", EventDTO.class).getPayload();
        return requestHandler
                .handle(() -> locationService.getNearbyEvents(allEvents, lat, lng, radiusKm))
                .error("location.fetch.nearby.failure")
                .success("location.fetch.nearby.success", Function.identity());
    }

}
