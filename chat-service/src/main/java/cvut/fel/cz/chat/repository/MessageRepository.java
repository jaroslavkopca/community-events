package cvut.fel.cz.chat.repository;

import cvut.fel.cz.chat.model.Message;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MessageRepository extends MongoRepository<Message, String> {
    Optional<Message> findTopByChatIdOrderByTimestampDesc(String chatId);

    Page<Message> findByChatId(String chatId, Pageable pageable);

    long countByChatIdAndTimestampAfter(String chatId, LocalDateTime timestamp);

    long countByChatId(String chatId);
}
