package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.model.enums.RequestType;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import java.util.List;

public interface RequestService {

    RequestDTO sendRequest(Long senderId, Long eventId, RequestType type);

    RequestDTO updateRequestStatus(Long requestId, RequestStatus status);

    List<RequestDTO> getUserRequests(Long userId);

    List<RequestDTO> getEventRequests(Long eventId);

}
