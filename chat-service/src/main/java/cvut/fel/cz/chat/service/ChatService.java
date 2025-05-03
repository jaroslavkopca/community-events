package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.ChatMessage;
import cvut.fel.cz.chat.model.dto.ChatDTO;
import cvut.fel.cz.chat.repository.ChatMessageRepository;
import cvut.fel.cz.chat.repository.ChatRepository;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {

    @Resource
    private ChatRepository chatRepository;
    @Resource
    private ChatMessageRepository messageRepository;
    @Resource
    private SimpMessagingTemplate messagingTemplate;

    public boolean isParticipant(String chatId, Long userId) {
        return chatRepository.findById(chatId)
                .map(chat -> chat
                        .getParticipantIds().contains(userId))
                .orElse(false);
    }

    public ChatMessage saveMessage(String chatId, Long senderId, String content) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found"));

        ChatMessage message = new ChatMessage();
        message.setChatId(chat.getId());
        message.setSenderId(String.valueOf(senderId));
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());

        return messageRepository.save(message);
    }

    public List<Long> getParticipantIds(String chatId) {
        return chatRepository.findById(chatId)
                .map(Chat::getParticipantIds)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found"));
    }

    public void broadcastToParticipants(ChatMessage message, List<Long> participantIds) {
        if (participantIds == null || participantIds.isEmpty()) return;

        for (Long participantId : participantIds) {
            if (participantId == null) continue;

            messagingTemplate.convertAndSendToUser(
                    participantId.toString(),
                    "/queue/messages",
                    message
            );
        }
    }

    public Chat createChat(List<Long> participantIds) {
        Chat chat = new Chat();
        chat.setParticipantIds(participantIds);
        return chatRepository.save(chat);
    }

    public List<ChatDTO> getChatsForUser(String userId) {
        return chatRepository.findByParticipantIdsContaining(Long.valueOf(userId)).stream()
                .map(chat -> {
                    String lastMessage = messageRepository
                            .findTopByChatIdOrderByTimestampDesc((chat.getId()))
                            .map(ChatMessage::getContent)
                            .orElse("No messages yet");

                    String title = "Chat with " + chat.getParticipantIds().size() + " people";
                    return new ChatDTO(chat.getId(), title, lastMessage, chat.getCreatedAt());
                })
                .toList();
    }

    public List<ChatMessage> getChatMessages(String chatId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        return messageRepository.findByChatId(chatId, pageable).getContent();
    }

}
