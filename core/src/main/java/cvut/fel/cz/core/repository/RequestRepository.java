package cvut.fel.cz.core.repository;

import cvut.fel.cz.core.model.Request;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestRepository extends GenericRepository<Request> {

    boolean existsByRequester_IdAndRecipient_IdAndEvent_Id(Long requesterId, Long recipientId, Long eventId);

    List<Request> findAllByEventId(Long eventId);

    List<Request> findAllByRequesterId(Long userId);

    List<Request>  findAllByRecipientId(Long userId);
}
