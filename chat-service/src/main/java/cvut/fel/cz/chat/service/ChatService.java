package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.ChatMessage;
import cvut.fel.cz.chat.model.ChatParticipant;
import cvut.fel.cz.chat.model.dto.SeenUpdateDTO;
import cvut.fel.cz.chat.model.dto.TypingDTO;
import cvut.fel.cz.chat.repository.ChatMessageRepository;
import cvut.fel.cz.chat.repository.ChatRepository;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    @Resource
    private ChatRepository chatRepository;
    @Resource
    private ChatMessageRepository messageRepository;
    @Resource
    private ChatMessageService messageService;
    @Resource
    private SimpMessagingTemplate messagingTemplate;
    @Resource
    private RestClientFactory restClient;

    public boolean isParticipant(String chatId, Long userId) {
        securityCheck(chatId, userId);
        return true;
    }

    public ChatMessage saveMessage(String chatId, ChatParticipant sender, String content) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found"));

        ChatMessage saved = messageService.save(chatId, sender, content, chat.getParticipants());

        chat.setLastUpdated(LocalDateTime.now());
        if (chat.getLastReadTimestamps() == null) {
            chat.setLastReadTimestamps(new HashMap<>());
        }
        chat.getLastReadTimestamps().put(sender.getId(), saved.getTimestamp());
        chatRepository.save(chat);

        List<Long> participantIds = getParticipantIds(saved.getChatId());
        broadcastToParticipants(saved, participantIds);

        return saved;
    }

    public List<Long> getParticipantIds(String chatId) {
        return chatRepository.findById(chatId)
                .map(chat -> chat.getParticipants().stream().map(ChatParticipant::getId).collect(Collectors.toList()))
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
    public void broadcastChatUpdate(Chat update, List<Long> participantIds) {
        if (participantIds == null || participantIds.isEmpty()) return;

        for (Long participantId : participantIds) {
            if (participantId == null) continue;
            messagingTemplate.convertAndSendToUser(
                    participantId.toString(),
                    "/queue/chat-update",
                    update);
        }
    }

    public void broadcastSeenUpdate(SeenUpdateDTO update, List<Long> participantIds) {
        for (Long participantId : participantIds) {
                messagingTemplate.convertAndSendToUser(
                        participantId.toString(),
                        "/queue/seen-update",
                        update
                );
        }
    }

    public void broadcastTyping(TypingDTO typing, List<Long> participantIds) {
        if (participantIds == null || participantIds.isEmpty()) return;

        for (Long participantId : participantIds) {
            if (participantId == null) continue;
            messagingTemplate.convertAndSendToUser(
                    participantId.toString(),
                    "/queue/typing",
                    typing);
        }
    }

    public Chat createChat(List<Long> participantIds) {
        Chat chat = new Chat();
        chat.setParticipants(participantIds.stream()
                .map(this::getChatParticipant)
                .filter(Objects::nonNull)
                .toList());
        chat.setCreatedAt(LocalDateTime.now());
        chat.setEventId("6");
        chat.setActive(true);
        return chatRepository.save(chat);

    }

    public Page<Chat> getChatsForUser(Long userId, Pageable pageable) {
        Page<Chat> chats = chatRepository.findByParticipantsId(userId, pageable);
        List<Chat> chatList = chats.stream()
                .peek(chat -> {
                    chat.setLastMessage(messageRepository.findTopByChatIdOrderByTimestampDesc(chat.getId()).orElse(null));
                })
                .toList();
        return new PageImpl<>(chatList, pageable, chats.getTotalElements());
    }

    public Page<ChatMessage> getChatMessages(String chatId, Pageable pageable) {
        securityCheck(chatId, SecurityUtils.getUserId());
        return messageRepository.findByChatId(chatId, pageable);
    }

    public Long getUnreadMessagesCount(String chatId) {
        Long userId = SecurityUtils.getUserId();
        securityCheck(chatId, userId);

        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found"));

        LocalDateTime lastSeen = chat.getLastReadTimestamps() != null
                ? chat.getLastReadTimestamps().get(userId)
                : null;

        if (lastSeen == null) {
            // User has not seen anything, count all messages
            return messageRepository.countByChatId(chatId);
        }

        return messageRepository.countByChatIdAndTimestampAfter(chatId, lastSeen);
    }

    private ChatParticipant getChatParticipant(Long userId) {
        try {
            String url = "/api/core/users/" + userId;
            ServiceResponse<UserDTO> response = restClient.get(url, UserDTO.class);

            if (response.isSuccess() && response.getPayload() != null) {
                return new ChatParticipant(response.getPayload().getId(), response.getPayload().getUsername());
            } else {
                log.warn("Could not fetch username for userId: {}", userId);
                return null;
            }
        } catch (Exception ex) {
            log.error("Error fetching username for userId: {}", userId, ex);
            return null;
        }
    }

    public void markChatSeen(SeenUpdateDTO update, ChatParticipant user) {
        Chat chat = chatRepository.findById(update.getChatId()).orElseThrow();
        securityCheck(chat.getId(), user.getId());

        if (chat.getLastReadTimestamps() == null) {
            chat.setLastReadTimestamps(new HashMap<>());
        }

        chat.getLastReadTimestamps().merge(user.getId(), update.getTimestamp(), (existing, newVal) ->
                newVal.isAfter(existing) ? newVal : existing
        );

        chatRepository.save(chat);
        broadcastSeenUpdate(update, getParticipantIds(chat.getId()));
    }

    public void setTyping(TypingDTO typingDTO) {
        chatRepository.findById(typingDTO.getChatId()).ifPresent(chat -> {
            securityCheck(chat.getId(), SecurityUtils.getUserId());
            typingDTO.setUserId(SecurityUtils.getUserId());
            broadcastTyping(typingDTO, getParticipantIds(chat.getId()));
        });
    }

    private void securityCheck(String chatId, Long userId) {
        if (!Objects.equals(SecurityUtils.getUserId(), userId)) {
            throw new IllegalArgumentException("User is not the one who sent the request.");
        }
        Optional<Chat> chat = chatRepository.findById(chatId);
        if (chat.isEmpty()) {
            throw new IllegalArgumentException("Chat not found");
        }
        List<ChatParticipant> participants = chat.get().getParticipants();
        if (participants == null) {
            throw new IllegalArgumentException("Chat participants list is null");
        }
        if (participants.stream().noneMatch(p -> p.getId().equals(userId))) {
            throw new IllegalArgumentException("Current user is not a participant of this chat");
        }
    }
    
}
