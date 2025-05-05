package cvut.fel.cz.chat.model;

import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "chat_messages")
public class Message {
    @Id
    private String id;
    private String chatId;
    private Long senderId;
    private String content;
    private LocalDateTime timestamp;
}
