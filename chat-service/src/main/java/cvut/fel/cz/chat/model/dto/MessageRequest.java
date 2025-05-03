package cvut.fel.cz.chat.model.dto;

import lombok.Data;

@Data
public class MessageRequest {
    private String chatId;
    private String content;
}
