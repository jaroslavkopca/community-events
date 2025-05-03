package cvut.fel.cz.chat.model.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatDTO {
    private String id;
    private String title;
    private String lastMessage;
    private LocalDateTime createdAt;
}
