package cvut.fel.cz.core.controller.request;

import cvut.fel.cz.core.service.request.JoinEventRequestService;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestValidatedDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.function.Function;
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

    /**
     * Publishes a join event request via Kafka to the orchestrator.
     * This call is asynchronous and responds with 202 Accepted.
     */
    @PostMapping
    public ServiceResponse<Void> joinEvent(@Valid @RequestBody JoinEventRequestDTO request) {
        return requestHandler.handle(() -> {
                    joinEventRequestService.publishJoinRequest(request);
                    return null;
                })
                .error("event.join.publish.failure")
                .success("event.join.publish.success", r -> null);
    }

    /**
     * Validates whether the current user can request to join a given event.
     */
    @PostMapping("/validate")
    public ServiceResponse<JoinEventRequestValidatedDTO> validateJoinRequest(
            @Valid @RequestBody JoinEventRequestDTO request
    ) {
        return requestHandler.handle(() -> joinEventRequestService.validate(request))
                .error("event.join.validate.failure")
                .success("event.join.validate.success", Function.identity());
    }

}
