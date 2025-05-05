package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.dto.MessageRequest;
import cvut.fel.cz.chat.model.dto.SeenUpdate;
import cvut.fel.cz.chat.model.dto.TypingUpdate;
import cvut.fel.cz.chat.service.WebSocketService;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import jakarta.annotation.Resource;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

/**
 * Handles incoming STOMP WebSocket messages.
 */
@Controller
public class WebSocketController {

    @Resource
    private WebSocketService webSocketService;
    @Resource
    private RequestHandler requestHandler;

    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload MessageRequest messageRequest) {
        requestHandler.handleVoid(() -> webSocketService.handleMessage(messageRequest))
                .success("chat.msg.send.success", r -> null);
    }

    @MessageMapping("/seen")
    public void updateSeen(@Payload SeenUpdate seenUpdate) {
        requestHandler.handleVoid(() -> webSocketService.handleSeen(seenUpdate))
                .success("chat.msg.seen.success", r -> null);
    }

    @MessageMapping("/typing")
    public void updateTyping(@Payload TypingUpdate typingUpdate) {
        requestHandler.handleVoid(() -> webSocketService.handleTyping(typingUpdate))
                .success("chat.msg.typing.success", r -> null);
    }

}
