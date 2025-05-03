package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.dto.MessageRequest;
import cvut.fel.cz.chat.service.ChatService;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    @Resource
    private ChatService chatService;

    @MessageMapping("/send")
    public void handleMessage(@Payload MessageRequest messageRequest) {
        Long senderId = SecurityUtils.getUserId();

        if (!chatService.isParticipant(messageRequest.getChatId(), senderId)) {
            throw new IllegalStateException("Unauthorized chat access. Closing WebSocket.");
        }

        var message = chatService.saveMessage(messageRequest.getChatId(), senderId, messageRequest.getContent());

        List<Long> participantIds = chatService.getParticipantIds(message.getChatId());
        chatService.broadcastToParticipants(message, participantIds);
    }

}
