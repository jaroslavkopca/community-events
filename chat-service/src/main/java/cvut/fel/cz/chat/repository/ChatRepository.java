package cvut.fel.cz.chat.repository;

import cvut.fel.cz.chat.model.Chat;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatRepository extends MongoRepository<Chat, String> {
    List<Chat> findByParticipantIdsContaining(Long userId);
}
