package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.ChatMessage;
import cvut.fel.cz.chat.repository.ChatMessageRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository repository;

    public ChatMessage save(Long chatId, Long senderId, String content) {
        ChatMessage message = new ChatMessage();
        message.setChatId(String.valueOf(chatId));
        message.setSenderId(String.valueOf(senderId));
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        return repository.save(message);
    }

    public List<ChatMessage> loadHistory(Long chatId) {
        return repository.findByChatIdOrderByTimestampAsc(chatId);
    }
}
