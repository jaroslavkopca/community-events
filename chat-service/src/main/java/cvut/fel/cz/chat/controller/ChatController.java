package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.Chat;
import cvut.fel.cz.chat.model.dto.CreateChatRequest;
import cvut.fel.cz.chat.service.ChatService;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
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

    /**
     * Creates a new chat with specified participant IDs.
     *
     * @param request payload containing participant IDs
     * @return created chat
     */
    @PostMapping
    public ServiceResponse<Chat> createChat(@RequestBody CreateChatRequest request) {
        return requestHandler.handle(() -> chatService.createChat(request.participantIds()))
                .success("chat.create.success", Function.identity());
    }

}
