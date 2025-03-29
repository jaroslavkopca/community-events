package cvut.fel.cz.core.controller.request;

import cvut.fel.cz.core.service.request.JoinEventRequestService;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestValidatedDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/request/join")
public class JoinEventRequestController {

    @Resource
    private JoinEventRequestService joinEventRequestService;
    @Resource
    private RequestHandler requestHandler;


    @PostMapping
    public ServiceResponse<?> joinEvent(@RequestBody JoinEventRequestDTO request) {
        joinEventRequestService.publishJoinRequest(request);
        return requestHandler.accepted();
    }

    @PostMapping("/validate")
    public ServiceResponse<JoinEventRequestValidatedDTO> validateJoinRequest(@RequestBody JoinEventRequestDTO request) {
        return requestHandler.handle("VALIDATE_JOIN_REQUEST", () -> joinEventRequestService.validate(request));
    }

}
