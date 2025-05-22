package cvut.fel.cz.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.Message;
import cvut.fel.cz.chat.model.dto.MessageRequest;
import cvut.fel.cz.chat.repository.ChatRepository;
import cvut.fel.cz.chat.repository.MessageRepository;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @InjectMocks
    private MessageService messageService;

    @Mock private ChatRepository chatRepository;
    @Mock private MessageRepository messageRepository;


    private final Long userId = 1L;

    @Test
    void createMessage_shouldSaveMessageAndUpdateChat() {
        Chat chat = new Chat();
        chat.setId("chat123");
        chat.setParticipantIds(List.of(userId));
        chat.setLastReadTimestamps(new HashMap<>());

        MessageRequest request = new MessageRequest("chat123", "hello");

        Message savedMessage = new Message();
        savedMessage.setChatId("chat123");
        savedMessage.setSenderId(userId);
        savedMessage.setContent("hello");
        savedMessage.setTimestamp(LocalDateTime.now());

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(userId);
            when(chatRepository.findById("chat123")).thenReturn(Optional.of(chat));
            when(messageRepository.save(any())).thenReturn(savedMessage);

            Message result = messageService.createMessage(request);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).isEqualTo("hello");

            verify(messageRepository).save(any());
            verify(chatRepository).save(chat);
            assertThat(chat.getLastUpdated()).isEqualTo(savedMessage.getTimestamp());
            assertThat(chat.getLastReadTimestamps()).containsEntry(userId, savedMessage.getTimestamp());
        }
    }

    @Test
    void getChatMessages_shouldReturnPageIfUserIsParticipant() {
        Chat chat = new Chat();
        chat.setId("chat1");
        chat.setParticipantIds(List.of(userId));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Message> page = new PageImpl<>(List.of(new Message()));

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(userId);
            when(chatRepository.findById("chat1")).thenReturn(Optional.of(chat));
            when(messageRepository.findByChatId("chat1", pageable)).thenReturn(page);

            Page<Message> result = messageService.getChatMessages("chat1", pageable);

            assertThat(result.getContent()).hasSize(1);
        }
    }

    @Test
    void getUnreadMessagesCount_shouldCountAllIfNeverSeen() {
        Chat chat = new Chat();
        chat.setId("chatX");
        chat.setParticipantIds(List.of(userId));
        chat.setLastReadTimestamps(null);

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(userId);
            when(chatRepository.findById("chatX")).thenReturn(Optional.of(chat));
            when(messageRepository.countByChatId("chatX")).thenReturn(5L);

            Long count = messageService.getUnreadMessagesCount("chatX");

            assertThat(count).isEqualTo(5L);
        }
    }

    @Test
    void getUnreadMessagesCount_shouldCountSinceLastSeen() {
        LocalDateTime seenAt = LocalDateTime.now().minusMinutes(10);
        Chat chat = new Chat();
        chat.setId("chatZ");
        chat.setParticipantIds(List.of(userId));
        chat.setLastReadTimestamps(Map.of(userId, seenAt));

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(userId);
            when(chatRepository.findById("chatZ")).thenReturn(Optional.of(chat));
            when(messageRepository.countByChatIdAndTimestampAfter("chatZ", seenAt)).thenReturn(2L);

            Long count = messageService.getUnreadMessagesCount("chatZ");

            assertThat(count).isEqualTo(2L);
        }
    }

    @Test
    void getChatMessages_shouldThrowIfNotParticipant() {
        Chat chat = new Chat();
        chat.setId("forbidden");
        chat.setParticipantIds(List.of(999L));

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(userId);
            when(chatRepository.findById("forbidden")).thenReturn(Optional.of(chat));

            assertThatThrownBy(() -> messageService.getChatMessages("forbidden", Pageable.unpaged()))
                    .isInstanceOf(SecurityException.class);
        }
    }

}
