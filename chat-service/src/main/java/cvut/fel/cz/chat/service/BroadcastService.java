package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.Message;
import cvut.fel.cz.chat.model.dto.TypingUpdate;
import cvut.fel.cz.chat.repository.ChatRepository;
import cvut.fel.cz.chat.repository.MessageRepository;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BroadcastService {

    @Resource
    private ChatRepository chatRepository;
    @Resource
    private MessageRepository messageRepository;
    @Resource
    private MessageService messageService;
    @Resource
    private SimpMessagingTemplate messagingTemplate;
    @Resource
    private RestClientFactory restClient;
    @Resource
    private ChatService chatService;

    public void broadcastSendMessage(Message message) {
        chatService.getChatParticipantIds(message.getChatId()).forEach(id -> {
            messagingTemplate.convertAndSendToUser(String.valueOf(id),
                    "/queue/messages",
                    message
            );
        });
    }

    public void broadcastUpdateChat(Chat chat) {
        chatService.getChatParticipantIds(chat.getId()).forEach(id -> {
            messagingTemplate.convertAndSendToUser(String.valueOf(id),
                    "/queue/update/chat",
                    chat
            );
        });
    }

    public void broadcastTyping(TypingUpdate update) {
        chatService.getChatParticipantIds(update.getChatId()).forEach(id -> {
            messagingTemplate.convertAndSendToUser(String.valueOf(id),
                    "/queue/typing",
                    update
            );
        });
    }

}
