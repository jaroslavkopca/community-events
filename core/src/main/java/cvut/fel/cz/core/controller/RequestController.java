package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.model.enums.RequestType;
import cvut.fel.cz.core.service.RequestService;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.http.ResponseEntity;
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

    @PostMapping("/{userId}/event/{eventId}")
    public ResponseEntity<RequestDTO> sendRequest(
            @PathVariable Long userId,
            @PathVariable Long eventId) {
        return ResponseEntity.ok(requestService.sendRequest(userId, eventId, RequestType.APPLICATION));
    }

    @PatchMapping("/{requestId}/status")
    public ResponseEntity<RequestDTO> updateRequestStatus(
            @PathVariable Long requestId,
            @RequestParam RequestStatus status) {
        return ResponseEntity.ok(requestService.updateRequestStatus(requestId, status));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RequestDTO>> getUserRequests(@PathVariable Long userId) {
        return ResponseEntity.ok(requestService.getUserRequests(userId));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<RequestDTO>> getRequestsForEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(requestService.getEventRequests(eventId));
    }

}
