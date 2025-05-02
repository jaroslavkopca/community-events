package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.Message;
import java.security.Principal;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

// ChatController.java
@Controller
public class ChatController {

    @MessageMapping("/send")
    @SendTo("/topic/messages")
    public Message sendMessage(@Payload Message message, Principal principal) {
        message.setSender(principal.toString());
        return message;
    }

}
