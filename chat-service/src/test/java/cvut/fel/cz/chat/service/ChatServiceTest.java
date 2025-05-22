package cvut.fel.cz.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.dto.SeenUpdate;
import cvut.fel.cz.chat.repository.ChatRepository;
import cvut.fel.cz.chat.repository.MessageRepository;
import cz.cvut.fel.infrastructure.dto.request.ChatRequestDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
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

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @InjectMocks
    private ChatService chatService;

    @Mock private ChatRepository chatRepository;
    @Mock private MessageRepository messageRepository;

    @Test
    void createChat_shouldCreateNewChatIfNoneExists() {
        ChatRequestDTO request = new ChatRequestDTO(10L, List.of(1L, 2L));
        when(chatRepository.findByParticipantIds(List.of(1L, 2L))).thenReturn(null);
        when(chatRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Chat chat = chatService.createChat(request);

        assertThat(chat).isNotNull();
        assertThat(chat.getEventId()).isEqualTo("10");
        assertThat(chat.isActive()).isTrue();
        verify(chatRepository).save(chat);
    }

    @Test
    void getChatById_shouldReturnChatIfUserIsParticipant() {
        Chat chat = new Chat();
        chat.setParticipantIds(List.of(1L, 2L));
        chat.setId("abc");

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(1L);
            when(chatRepository.findById("abc")).thenReturn(Optional.of(chat));

            Chat result = chatService.getChatById("abc");

            assertThat(result).isSameAs(chat);
        }
    }

    @Test
    void getChats_shouldReturnPaginatedChatsWithLastMessages() {
        Chat chat = new Chat();
        chat.setId("c1");
        chat.setParticipantIds(List.of(5L));

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(5L);
            when(chatRepository.findByParticipantIds(eq(5L), any()))
                    .thenReturn(new PageImpl<>(List.of(chat)));
            when(messageRepository.findTopByChatIdOrderByTimestampDesc("c1"))
                    .thenReturn(Optional.empty());

            Page<Chat> result = chatService.getChats(PageRequest.of(0, 10));

            assertThat(result.getContent()).hasSize(1);
            verify(chatRepository).findByParticipantIds(eq(5L), any());
        }
    }

    @Test
    void updateSeen_shouldUpdateTimestampForCurrentUser() {
        Chat chat = new Chat();
        chat.setId("c1");
        chat.setParticipantIds(List.of(3L));
        chat.setLastReadTimestamps(new HashMap<>());

        SeenUpdate update = new SeenUpdate("c1", LocalDateTime.now());

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(3L);
            when(chatRepository.findById("c1")).thenReturn(Optional.of(chat));
            when(chatRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Chat updated = chatService.updateSeen(update);

            assertThat(updated.getLastReadTimestamps()).containsKey(3L);
        }
    }

    @Test
    void getChatById_shouldThrowIfUserNotParticipant() {
        Chat chat = new Chat();
        chat.setParticipantIds(List.of(99L));
        chat.setId("secret");

        try (MockedStatic<SecurityUtils> utils = mockStatic(SecurityUtils.class)) {
            utils.when(SecurityUtils::getUserId).thenReturn(1L);
            when(chatRepository.findById("secret")).thenReturn(Optional.of(chat));

            assertThatThrownBy(() -> chatService.getChatById("secret"))
                    .isInstanceOf(SecurityException.class)
                    .hasMessageContaining("Unauthorized access");
        }
    }
}
