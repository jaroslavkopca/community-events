package cvut.fel.cz.chat.model;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "chats")
public class Chat {
    @Id
    private String id;

    private LocalDateTime createdAt = LocalDateTime.now();

    private List<Long> participantIds;
}
