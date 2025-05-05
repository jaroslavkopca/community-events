package cvut.fel.cz.chat.repository;

import cvut.fel.cz.chat.model.Participant;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ParticipantRepository extends MongoRepository<Participant, String> {
    Optional<Participant> findByUserId(Long userId);
    boolean existsByUserId(Long userId);

}
