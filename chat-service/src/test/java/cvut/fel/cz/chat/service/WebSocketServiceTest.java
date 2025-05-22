package cvut.fel.cz.chat.service;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.Message;
import cvut.fel.cz.chat.model.dto.MessageRequest;
import cvut.fel.cz.chat.model.dto.SeenUpdate;
import cvut.fel.cz.chat.model.dto.TypingUpdate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class WebSocketServiceTest {

    @InjectMocks
    private WebSocketService webSocketService;

    @Mock private BroadcastService broadcastService;
    @Mock private ChatService chatService;
    @Mock private MessageService messageService;


    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void handleMessage_shouldCreateAndBroadcastMessage() {
        MessageRequest request = new MessageRequest();
        Message message = new Message();

        when(messageService.createMessage(request)).thenReturn(message);

        webSocketService.handleMessage(request);

        verify(messageService).createMessage(request);
        verify(broadcastService).broadcastSendMessage(message);
    }

    @Test
    void handleSeen_shouldUpdateAndBroadcastChat() {
        SeenUpdate update = new SeenUpdate("chat123", LocalDateTime.now().minusMinutes(10L));

        Chat updatedChat = new Chat();
        when(chatService.updateSeen(any(SeenUpdate.class))).thenReturn(updatedChat);

        webSocketService.handleSeen(update);

        verify(chatService).updateSeen(argThat(u -> u.getChatId().equals("chat123") && u.getTimestamp() != null));
        verify(broadcastService).broadcastUpdateChat(updatedChat);
    }

    @Test
    void handleTyping_shouldEnrichAndBroadcastTypingUpdate() {
        TypingUpdate update = new TypingUpdate();
        update.setChatId("chatABC");

        TypingUpdate enriched = new TypingUpdate();
        when(chatService.updateTyping(update)).thenReturn(enriched);

        webSocketService.handleTyping(update);

        verify(chatService).updateTyping(update);
        verify(broadcastService).broadcastTyping(enriched);
    }

}
