package cvut.fel.cz.chat.model.dto;

import lombok.Data;

@Data
public class TypingDTO {
    private String chatId;
    private Long userId;
    private boolean typing;
}
