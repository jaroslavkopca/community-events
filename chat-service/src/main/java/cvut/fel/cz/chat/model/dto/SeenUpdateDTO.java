package cvut.fel.cz.chat.model.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SeenUpdateDTO {
    private String chatId;
    private Long seenByUserId;
    private LocalDateTime timestamp;
}
