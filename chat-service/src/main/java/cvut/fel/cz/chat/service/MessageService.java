package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.Message;
import cvut.fel.cz.chat.model.dto.MessageRequest;
import cvut.fel.cz.chat.repository.ChatRepository;
import cvut.fel.cz.chat.repository.MessageRepository;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageService {

    @Resource private ChatRepository chatRepository;
    @Resource private MessageRepository messageRepository;

    /**
     * Create a message in a chat and update the chat's metadata.
     *
     * @param messageRequest the input DTO
     * @return the created message
     */
    @Transactional
    public Message createMessage(MessageRequest messageRequest) {
        Long senderId = SecurityUtils.getUserId();

        Chat chat = getChatOrThrow(messageRequest.getChatId());
        validateUserInChat(chat, senderId);

        Message message = new Message();
        message.setChatId(chat.getId());
        message.setContent(messageRequest.getContent());
        message.setTimestamp(LocalDateTime.now());
        message.setSenderId(senderId);

        Message savedMessage = messageRepository.save(message);

        chat.setLastUpdated(savedMessage.getTimestamp());
        chat.getLastReadTimestamps().put(senderId, savedMessage.getTimestamp());
        chatRepository.save(chat);

        return savedMessage;
    }

    /**
     * Retrieve a page of messages for a chat.
     *
     * @param chatId chat ID
     * @param pageable pagination
     * @return page of messages
     */
    public Page<Message> getChatMessages(String chatId, Pageable pageable) {
        Long currentUserId = SecurityUtils.getUserId();
        Chat chat = getChatOrThrow(chatId);
        validateUserInChat(chat, currentUserId);

        return messageRepository.findByChatId(chatId, pageable);
    }

    /**
     * Count unread messages for the current user in a chat.
     *
     * @param chatId chat ID
     * @return number of unread messages
     */
    public Long getUnreadMessagesCount(String chatId) {
        Long userId = SecurityUtils.getUserId();
        Chat chat = getChatOrThrow(chatId);
        validateUserInChat(chat, userId);

        LocalDateTime lastSeen = chat.getLastReadTimestamps() != null
                ? chat.getLastReadTimestamps().get(userId)
                : null;

        if (lastSeen == null) {
            return messageRepository.countByChatId(chatId);
        }

        return messageRepository.countByChatIdAndTimestampAfter(chatId, lastSeen);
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
