package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.ChatMessage;
import cvut.fel.cz.chat.model.dto.ChatDTO;
import cvut.fel.cz.chat.model.dto.CreateChatRequest;
import cvut.fel.cz.chat.service.ChatService;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.function.Function;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ChatController {

    @Resource
    private RequestHandler requestHandler;
    @Resource
    private ChatService chatService;

    @GetMapping
    @ResponseBody
    public ServiceResponse<List<ChatDTO>> getAllChats() {
        return requestHandler.handle(() -> {
                    String userId = String.valueOf(SecurityUtils.getUserId());
                    List<ChatDTO> chats = chatService.getChatsForUser(userId);
                    return chats;
                })
                .error("chat.getAll.error")
                .success("chat.getAll.success", Function.identity());
    }

    @PostMapping
    @ResponseBody
    public ServiceResponse<ChatDTO> createChat(@RequestBody CreateChatRequest request) {
        return requestHandler.handle(() -> {
            Chat chat = chatService.createChat(request.participantIds());
            return new ChatDTO(chat.getId(), "Chat", "No messages yet", chat.getCreatedAt());
        }).success("chat.create.success", Function.identity());
    }

    @GetMapping("/messages")
    @ResponseBody
    public ServiceResponse<List<ChatMessage>> getChatMessages(
            @RequestParam("chatId") String chatId,
            @RequestParam("page") int page,
            @RequestParam("size") int size) {
        return requestHandler.handle(() -> {
            return chatService.getChatMessages(chatId, page, size);
        }).success("chat.messages.fetched", Function.identity());
    }



}
