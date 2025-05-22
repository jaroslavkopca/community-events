package cvut.fel.cz.chat.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.Message;
import cvut.fel.cz.chat.model.dto.TypingUpdate;
import cvut.fel.cz.chat.repository.ChatRepository;
import cvut.fel.cz.chat.repository.MessageRepository;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;

class BroadcastServiceTest {

    @Mock private ChatRepository chatRepository;
    @Mock private MessageRepository messageRepository;
    @Mock private MessageService messageService;
    @Mock private SimpMessagingTemplate messagingTemplate;
    @Mock private RestClientFactory restClient;
    @Mock private ChatService chatService;

    @InjectMocks private BroadcastService broadcastService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void broadcastSendMessage_shouldSendMessageToAllParticipants() {
        Message message = new Message();
        message.setChatId("chat123");

        when(chatService.getChatParticipantIds("chat123")).thenReturn(List.of(1L, 2L));

        broadcastService.broadcastSendMessage(message);

        verify(messagingTemplate).convertAndSendToUser("1", "/queue/messages", message);
        verify(messagingTemplate).convertAndSendToUser("2", "/queue/messages", message);
    }

    @Test
    void broadcastUpdateChat_shouldSendChatUpdateToAllParticipants() {
        Chat chat = new Chat();
        chat.setId("chatX");

        when(chatService.getChatParticipantIds("chatX")).thenReturn(List.of(3L, 4L));

        broadcastService.broadcastUpdateChat(chat);

        verify(messagingTemplate).convertAndSendToUser("3", "/queue/update/chat", chat);
        verify(messagingTemplate).convertAndSendToUser("4", "/queue/update/chat", chat);
    }

    @Test
    void broadcastTyping_shouldSendTypingIndicatorToAllParticipants() {
        TypingUpdate update = new TypingUpdate();
        update.setChatId("chatT");

        when(chatService.getChatParticipantIds("chatT")).thenReturn(List.of(5L, 6L));

        broadcastService.broadcastTyping(update);

        verify(messagingTemplate).convertAndSendToUser("5", "/queue/typing", update);
        verify(messagingTemplate).convertAndSendToUser("6", "/queue/typing", update);
    }

}
