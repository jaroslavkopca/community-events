package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.ChatMessage;
import cvut.fel.cz.chat.model.dto.CreateChatRequest;
import cvut.fel.cz.chat.service.ChatService;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ChatController {

    @Resource
    private RequestHandler requestHandler;
    @Resource
    private ChatService chatService;

    @GetMapping
    @ResponseBody
    public ServiceResponse<Page<Chat>> getAllChats(
            @PageableDefault(sort = "lastUpdated", direction = Sort.Direction.ASC) Pageable pageable) {
        return requestHandler.handle(() -> {
                    Long userId = SecurityUtils.getUserId();
                    return chatService.getChatsForUser(userId, pageable);
                })
                .error("chat.getAll.error")
                .success("chat.getAll.success", Function.identity());
    }


    @PostMapping
    @ResponseBody
    public ServiceResponse<Chat> createChat(@RequestBody CreateChatRequest request) {
        return requestHandler.handle(() -> {
            return chatService.createChat(request.participantIds());
        }).success("chat.create.success", Function.identity());
    }


    @GetMapping("/messages")
    @ResponseBody
    public ServiceResponse<Page<ChatMessage>> getChatMessages(
            String chatId,
            @PageableDefault(sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return requestHandler.handle(() -> chatService.getChatMessages(chatId, pageable))
                .success("chat.messages.fetched", Function.identity());
    }

    @GetMapping("/messages/unreadCount")
    @ResponseBody
    public ServiceResponse<Long> getUnreadMessagesCount(
            String chatId) {
        return requestHandler.handle(() -> chatService.getUnreadMessagesCount(chatId))
                .success("chat.unreadCount.messages.fetched", Function.identity());
    }

}
