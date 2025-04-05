package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.model.enums.RequestType;
import cvut.fel.cz.core.service.RequestService;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.function.Function;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/requests")
public class RequestController {

    @Resource
    private RequestService requestService;

    @Resource
    private RequestHandler requestHandler;

    @PostMapping("/{userId}/event/{eventId}")
    public ServiceResponse<RequestDTO> sendRequest(
            @PathVariable Long userId,
            @PathVariable Long eventId) {
        return requestHandler.handle(() ->
                        requestService.sendRequest(userId, eventId, RequestType.APPLICATION))
                .error("request.send.failure")
                .success("request.send.success", Function.identity());
    }

    @PatchMapping("/{requestId}/status")
    public ServiceResponse<RequestDTO> updateRequestStatus(
            @PathVariable Long requestId,
            @RequestParam RequestStatus status) {
        return requestHandler.handle(() ->
                        requestService.updateRequestStatus(requestId, status))
                .error("request.status.update.failure")
                .success("request.status.update.success", Function.identity());
    }

    @GetMapping("/user/{userId}")
    public ServiceResponse<List<RequestDTO>> getUserRequests(@PathVariable Long userId) {
        return requestHandler.handle(() ->
                        requestService.getUserRequests(userId))
                .error("request.user.list.failure")
                .success("request.user.list.success", Function.identity());
    }

    @GetMapping("/event/{eventId}")
    public ServiceResponse<List<RequestDTO>> getRequestsForEvent(@PathVariable Long eventId) {
        return requestHandler.handle(() ->
                        requestService.getEventRequests(eventId))
                .error("request.event.list.failure")
                .success("request.event.list.success", Function.identity());
    }
}
