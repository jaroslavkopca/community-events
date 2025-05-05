package cvut.fel.cz.chat.repository;

import cvut.fel.cz.chat.model.Chat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatRepository extends MongoRepository<Chat, String> {
    Page<Chat> findByParticipantIds(Long userId, Pageable pageable);

}
