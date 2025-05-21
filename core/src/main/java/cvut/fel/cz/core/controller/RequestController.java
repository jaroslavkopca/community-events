package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.service.RequestService;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.dto.request.RequestStatusUpdateDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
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
@RequestMapping("/requests")
public class RequestController {

    @Resource
    private RequestService requestService;

    @Resource
    private RequestHandler requestHandler;

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/apply/{eventId}")
    public ServiceResponse<RequestDTO> applyRequest(@PathVariable Long eventId) {
        return requestHandler.handle(() -> requestService.applyRequest(SecurityUtils.getUserId(), eventId))
                .error("request.send.failure")
                .success("request.send.success", Function.identity());
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    @PostMapping("/invite/{userId}")
    public ServiceResponse<RequestDTO> inviteRequest(@PathVariable Long userId) {
        return requestHandler.handle(() -> requestService.inviteRequest(userId))
                .error("request.send.failure")
                .success("request.send.success", Function.identity());
    }

    @GetMapping("/user/{userId}")
    public ServiceResponse<List<RequestDTO>> getUserRequests(@PathVariable Long userId) {
        return requestHandler.handle(() -> requestService.getUserRequests(userId))
                .error("request.user.list.failure")
                .success("request.user.list.success", Function.identity());
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    @GetMapping("/event/{eventId}")
   public ServiceResponse<List<RequestDTO>> getEventRequests(@PathVariable Long eventId) {
        return requestHandler.handle(() -> requestService.getEventRequests(eventId))
                .error("request.event.list.failure")
                .success("request.event.list.success", Function.identity());
    }

    @PostMapping("/{requestId}/cancel")
    public ServiceResponse<RequestDTO> cancelRequest(@PathVariable Long requestId) {
        return requestHandler.handle(() -> requestService.cancelRequest(requestId))
                .error("request.cancel.failure")
                .success("request.cancel.success", Function.identity());
    }

    @PostMapping("/{requestId}/accept")
    public ServiceResponse<RequestDTO> acceptRequest(@PathVariable Long requestId) {
        return requestHandler.handle(() -> requestService.acceptRequest(requestId))
                .error("request.accept.failure")
                .success("request.accept.success", Function.identity());
    }

    @PostMapping("/{requestId}/decline")
    public ServiceResponse<RequestDTO> declineRequest(@PathVariable Long requestId) {
        return requestHandler.handle(() -> requestService.declineRequest(requestId))
                .error("request.decline.failure")
                .success("request.decline.success", Function.identity());
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PatchMapping("/{requestId}/status")
    public ServiceResponse<RequestDTO> updateRequestStatus(
            @RequestBody RequestStatusUpdateDTO requestStatusUpdateDTO) {
        return requestHandler.handle(() -> requestService.updateRequestStatus(requestStatusUpdateDTO.getRequestId(),
                        RequestStatus.valueOf(requestStatusUpdateDTO.getStatus())))
                .error("request.status.update.failure")
                .success("request.status.update.success", Function.identity());
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @DeleteMapping("/{requestId}")
    public ServiceResponse<Void> deleteRequest(@PathVariable Long requestId) {
        return requestHandler.handleVoid(() -> requestService.deleteRequest(requestId))
                .error("request.delete.failure")
                .success("request.delete.success", Function.identity());
    }


}
