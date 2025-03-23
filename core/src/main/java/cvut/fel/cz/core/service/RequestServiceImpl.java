package cvut.fel.cz.core.service;

import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.model.enums.RequestType;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RequestServiceImpl implements RequestService {

    @Override
    public RequestDTO sendRequest(Long senderId, Long eventId, RequestType type) {
        return null;
    }

    @Override
    public RequestDTO updateRequestStatus(Long requestId, RequestStatus status) {
        return null;
    }

    @Override
    public List<RequestDTO> getUserRequests(Long userId) {
        return null;
    }

    @Override
    public List<RequestDTO> getEventRequests(Long eventId) {
        return null;
    }

}
