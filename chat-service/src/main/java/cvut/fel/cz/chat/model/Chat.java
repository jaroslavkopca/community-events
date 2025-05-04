package cvut.fel.cz.chat.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "chats")
@Data
public class Chat {

    @Id
    private String id;

    private String eventId;
    private boolean active;

    private List<ChatParticipant> participants;
    private ChatMessage lastMessage;

    private Map<Long, LocalDateTime> lastReadTimestamps;

    private LocalDateTime lastUpdated;

    private LocalDateTime createdAt = LocalDateTime.now();
}
