package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.dto.SeenUpdate;
import cvut.fel.cz.chat.model.dto.TypingUpdate;
import cvut.fel.cz.chat.repository.ChatRepository;
import cvut.fel.cz.chat.repository.MessageRepository;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.dto.request.ChatRequestDTO;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    @Resource
    private ChatRepository chatRepository;
    @Resource
    private MessageRepository messageRepository;

    /**
     * Create or reactivate a chat between specified participants and associate it with an event.
     *
     * @param request ChatRequestDTO containing participant IDs and event ID
     * @return the newly created or updated chat
     */
    @Transactional
    public Chat createChat(ChatRequestDTO request) {
        List<Long> participantIds = request.getUserIds();
        String eventId = String.valueOf(request.getEventId());

        Chat chat = chatRepository.findByParticipantIds(participantIds);

        if (chat != null) {
            chat.setEventId(eventId);
            chat.setActive(true);
        } else {
            chat = new Chat();
            chat.setParticipantIds(participantIds);
            chat.setEventId(eventId);
            chat.setActive(true);
            chat.setLastMessage(null);
            chat.setLastReadTimestamps(
                    participantIds.stream()
                            .collect(Collectors.toMap(id -> id, id -> LocalDateTime.now()))
            );
        }
        chat.setLastUpdated(LocalDateTime.now());
        return chatRepository.save(chat);
    }

    public Chat getChatById(String id) {
        Chat chat = chatRepository.findById(id)
                .orElseThrow();
        if (chat.getParticipantIds().contains(SecurityUtils.getUserId())) {
            return chat;
        } else {
            throw new SecurityException("Unauthorized access to chat " + id + " by user " + SecurityUtils.getUserId());
        }
    }

    public String getChatByUser(String id) {
        Long currentUserId = SecurityUtils.getUserId();
        Long targetUserId = Long.parseLong(id);
        Chat chat = chatRepository.findByParticipantIds(List.of(currentUserId, targetUserId));

        if (chat == null) {
            log.info("Chat not found for user {} and target user {}", currentUserId, targetUserId);
            return null;
        }

        validateUserInChat(chat, currentUserId);
        return chat.getId();
    }

    public Chat deactivateChat(String id) {
        Chat chat = chatRepository.findById(id)
                .orElseThrow();
        chat.setActive(false);
        return chatRepository.save(chat);
    }

    public Chat deactivateChatForRequest(RequestDTO request) {
        Chat chat = chatRepository.findByParticipantIds(List.of(request.getRecipientId(), request.getRequesterId()));
        chat.setActive(false);
        return chatRepository.save(chat);
    }

    /**
     * Get all chats for the current user with last message info.
     *
     * @param pageable pagination information
     * @return paged list of chats
     */
    public Page<Chat> getChats(Pageable pageable) {
        Long currentUserId = SecurityUtils.getUserId();
        Page<Chat> chats = chatRepository.findByParticipantIds(currentUserId, pageable);

        List<Chat> chatList = chats.stream()
                .peek(chat -> messageRepository.findTopByChatIdOrderByTimestampDesc(chat.getId())
                        .ifPresent(chat::setLastMessage))
                .collect(Collectors.toList());

        return new PageImpl<>(chatList, pageable, chats.getTotalElements());
    }

    /**
     * Update "seen" timestamp for the current user in the specified chat.
     *
     * @param update seen update payload
     * @return updated Chat
     */
    @Transactional
    public Chat updateSeen(SeenUpdate update) {
        Long currentUserId = SecurityUtils.getUserId();

        Chat chat = getChatOrThrow(update.getChatId());
        validateUserInChat(chat, currentUserId);

        chat.getLastReadTimestamps().put(currentUserId, update.getTimestamp());
        return chatRepository.save(chat);
    }

    /**
     * Validate typing update for this user and return the enriched object.
     *
     * @param update typing update input
     * @return enriched update
     */
    public TypingUpdate updateTyping(TypingUpdate update) {
        Long currentUserId = SecurityUtils.getUserId();
        Chat chat = getChatOrThrow(update.getChatId());
        validateUserInChat(chat, currentUserId);
        update.setUserId(currentUserId);
        return update;
    }

    /**
     * Get participant IDs of the specified chat.
     *
     * @param chatId chat ID
     * @return list of user IDs
     */
    public List<Long> getChatParticipantIds(String chatId) {
        return getChatOrThrow(chatId).getParticipantIds();
    }

    /**
     * Get a chat by ID or throw.
     */
    private Chat getChatOrThrow(String chatId) {
        return chatRepository.findById(chatId)
                .orElseThrow(() -> new NoSuchElementException("Chat not found: " + chatId));
    }

    /**
     * Validate that a user is a participant of a chat.
     */
    private void validateUserInChat(Chat chat, Long userId) {
        if (!chat.getParticipantIds().contains(userId)) {
            throw new SecurityException("Unauthorized access to chat " + chat.getId() + " by user " + userId);
        }
    }

}
