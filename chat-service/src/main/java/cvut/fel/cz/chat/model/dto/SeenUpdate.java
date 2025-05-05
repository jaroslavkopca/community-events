package cvut.fel.cz.chat.model.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SeenUpdate {
    private String chatId;
    private LocalDateTime timestamp;
}
