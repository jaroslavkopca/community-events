package cvut.fel.cz.chat.repository;

import cvut.fel.cz.chat.model.Chat;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatRepository extends MongoRepository<Chat, String> {
    Page<Chat> findByParticipantIds(Long userId, Pageable pageable);

    @Query("SELECT c FROM Chat c WHERE c.participantIds = :participantIds")
    Chat findByParticipantIds(@Param("participantIds") List<Long> participantIds);

}
