package cvut.fel.cz.chat.model.dto;

import lombok.Data;

@Data
public class TypingUpdate {
    private String chatId;
    private Long userId;
    private boolean typing;
}
