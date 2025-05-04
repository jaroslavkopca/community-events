package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.ChatMessage;
import cvut.fel.cz.chat.model.ChatParticipant;
import cvut.fel.cz.chat.repository.ChatMessageRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository repository;

    public ChatMessage save(String chatId, ChatParticipant sender, String content, List<ChatParticipant> participants) {
        ChatMessage message = new ChatMessage();
        message.setChatId(chatId);
        message.setSender(sender);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        return repository.save(message);
    }

    private Set<ChatParticipant> getUnreadBy(List<ChatParticipant> participants, Long senderId) {
        return participants.stream()
                .filter(p -> !p.getId().equals(senderId))
                .collect(Collectors.toSet());
    }

    public List<ChatMessage> loadHistory(Long chatId) {
        return repository.findByChatIdOrderByTimestampAsc(chatId);
    }
}
