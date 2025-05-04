package cvut.fel.cz.chat.repository;

import cvut.fel.cz.chat.model.ChatMessage;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {
    List<ChatMessage> findByChatIdOrderByTimestampAsc(Long chatId);

    Optional<ChatMessage> findTopByChatIdOrderByTimestampDesc(String chatId);

    Page<ChatMessage> findByChatId(String chatId, Pageable pageable);

    long countByChatIdAndTimestampAfter(String chatId, LocalDateTime timestamp);

    long countByChatId(String chatId);

}
