package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.service.BroadcastService;
import cvut.fel.cz.chat.service.ChatService;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.dto.request.ChatRequestDTO;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing chats (create, list).
 */
@RestController
public class ChatController {

    @Resource
    private RequestHandler requestHandler;
    @Resource
    private  ChatService chatService;
    @Resource
    private BroadcastService broadcastService;

    @GetMapping("/{id}")
    public ServiceResponse<Chat> getChatById(@PathVariable String id) {
        return requestHandler.handle(() -> chatService.getChatById(id))
                .success("chat.get.success", Function.identity());
    }
    @GetMapping("/user/{id}")
    public ServiceResponse<String> getChatByUser(@PathVariable String id) {
        return requestHandler.handle(() -> chatService.getChatByUser(id))
                .success("chat.get.success", Function.identity());
    }

    /**
     * Returns paginated list of chats for the current user.
     *
     * @param pageable pagination and sort parameters
     * @return paged list of chats
     */
    @GetMapping
    public ServiceResponse<Page<Chat>> getAllChats(
            @PageableDefault(sort = "lastUpdated", direction = Sort.Direction.DESC) Pageable pageable) {
        return requestHandler.handle(() -> chatService.getChats(pageable))
                .success("chat.getAll.success", Function.identity());
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PostMapping
    public ServiceResponse<Chat> initChat(@RequestBody ChatRequestDTO request) {
        return requestHandler.handle(() -> {
                Chat chat = chatService.createChat(request);
                broadcastService.broadcastUpdateChat(chat);
                return chat;
                }).success("chat.create.success", Function.identity());
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PatchMapping("/deactivate")
    public ServiceResponse<Void> deactivateChat(@RequestBody RequestDTO request) {
        return requestHandler.handleVoid(() -> {
            Chat chat = chatService.deactivateChatForRequest(request);
            broadcastService.broadcastUpdateChat(chat);
        }).success("chat.create.success", Function.identity());
    }

}
