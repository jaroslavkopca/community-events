package cvut.fel.cz.chat.model;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import org.springframework.data.annotation.Id;

@Data
public abstract class AbstractChat {

    @Id
    private String id;

    private LocalDateTime createdAt = LocalDateTime.now();

    private List<ChatMessage> messages;

}
