package cvut.fel.cz.core.service.request;

import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestValidatedDTO;

public interface JoinEventRequestService {

    void publishJoinRequest(JoinEventRequestDTO request);

    JoinEventRequestValidatedDTO validate(JoinEventRequestDTO request);

}
