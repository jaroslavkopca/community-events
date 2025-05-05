package cvut.fel.cz.chat.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "chats")
@Data
public class Chat {

    @Id
    private String id;

    private String eventId;
    private boolean active;
    private List<Long> participantIds;
    private Message lastMessage;
    private Map<Long, LocalDateTime> lastReadTimestamps;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime lastUpdated;

}
