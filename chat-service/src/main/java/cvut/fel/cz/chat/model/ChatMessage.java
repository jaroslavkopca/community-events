package cvut.fel.cz.chat.model;

import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "messages")
public class ChatMessage {
    @Id
    private String id;

    private String chatId;
    private String content;
    private String senderId;
    private LocalDateTime timestamp = LocalDateTime.now();
}
