package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.Message;
import cvut.fel.cz.chat.model.dto.MessageRequest;
import cvut.fel.cz.chat.model.dto.SeenUpdate;
import cvut.fel.cz.chat.model.dto.TypingUpdate;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketService {

    @Resource private BroadcastService broadcastService;
    @Resource private ChatService chatService;
    @Resource private MessageService messageService;

    /**
     * Handle incoming message from WebSocket, persist and broadcast to chat participants.
     *
     * @param messageRequest message to process
     */
    public void handleMessage(MessageRequest messageRequest) {
        Message savedMessage = messageService.createMessage(messageRequest);
        broadcastService.broadcastSendMessage(savedMessage);
    }

    /**
     * Handle "seen" updates from WebSocket and broadcast the chat update.
     *
     * @param seenUpdate contains chatId
     */
    public void handleSeen(SeenUpdate seenUpdate) {
        seenUpdate.setTimestamp(LocalDateTime.now());

        Chat updatedChat = chatService.updateSeen(seenUpdate);
        broadcastService.broadcastUpdateChat(updatedChat);
    }

    /**
     * Handle typing updates and broadcast to other participants.
     *
     * @param typingUpdate typing payload
     */
    public void handleTyping(TypingUpdate typingUpdate) {
        TypingUpdate enriched = chatService.updateTyping(typingUpdate);
        broadcastService.broadcastTyping(enriched);
    }
}
