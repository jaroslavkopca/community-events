package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.Participant;
import cvut.fel.cz.chat.service.ParticipantService;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.function.Function;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing chat participants.
 */
@RestController
@RequestMapping("/participants")
public class ParticipantController {

    @Resource
    private ParticipantService participantService;
    @Resource
    private RequestHandler requestHandler;

    /**
     * Returns existing participant details for given user IDs.
     * Ensures all participants exist (creates via core service if missing).
     *
     * @param ids list of user IDs
     * @return list of Participant objects
     */
    @GetMapping
    public ServiceResponse<List<Participant>> getParticipants(@RequestParam List<Long> ids) {
        return requestHandler.handle(() ->
                ids.stream()
                        .map(participantService::getParticipant)
                        .toList()
        ).success("chat.participants.fetched", Function.identity());
    }

}
