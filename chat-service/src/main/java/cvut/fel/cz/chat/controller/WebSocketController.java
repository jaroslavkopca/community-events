package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.ChatParticipant;
import cvut.fel.cz.chat.model.dto.MessageRequest;
import cvut.fel.cz.chat.model.dto.SeenUpdateDTO;
import cvut.fel.cz.chat.model.dto.TypingDTO;
import cvut.fel.cz.chat.service.ChatService;
import cvut.fel.cz.chat.utils.ParticipantUtils;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    @Resource
    private ChatService chatService;

    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload MessageRequest messageRequest) {
        Long senderId = SecurityUtils.getUserId();

        if (!chatService.isParticipant(messageRequest.getChatId(), senderId)) {
            throw new IllegalStateException("Unauthorized chat access. Closing WebSocket.");
        }

        chatService.saveMessage(messageRequest.getChatId(), new ChatParticipant(SecurityUtils.getUserId(), SecurityUtils.getUsername()), messageRequest.getContent());
    }

    @MessageMapping("/seen")
    public void seen(@Payload SeenUpdateDTO update) {
        update.setTimestamp(LocalDateTime.now());
        chatService.markChatSeen(update, ParticipantUtils.getCurrentChatParticipant());
    }

    @MessageMapping("/typing")
    public void typing(@Payload TypingDTO typingDTO) {
        Long userId = SecurityUtils.getUserId();
        chatService.setTyping(typingDTO);
    }

}
