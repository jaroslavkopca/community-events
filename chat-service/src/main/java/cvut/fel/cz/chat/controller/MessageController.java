package cvut.fel.cz.chat.controller;

import cvut.fel.cz.chat.model.Message;
import cvut.fel.cz.chat.service.MessageService;
import cz.cvut.fel.infrastructure.request.response.RequestHandler;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for chat message retrieval and unread count.
 */
@RestController
@RequestMapping("/messages")
public class MessageController {

    @Resource
    private RequestHandler requestHandler;
    @Resource
    private MessageService messageService;

    /**
     * Returns a paginated list of messages for a chat.
     *
     * @param chatId chat ID
     * @param pageable paging config
     * @return page of messages
     */
    @GetMapping
    public ServiceResponse<Page<Message>> getChatMessages(
            @RequestParam String chatId,
            @PageableDefault(sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return requestHandler.handle(() -> messageService.getChatMessages(chatId, pageable))
                .success("chat.messages.fetched", Function.identity());
    }

    /**
     * Returns the unread message count for the current user in a chat.
     *
     * @param chatId chat ID
     * @return number of unread messages
     */
    @GetMapping("/unread")
    public ServiceResponse<Long> getUnreadMessagesCount(@RequestParam String chatId) {
        return requestHandler.handle(() -> messageService.getUnreadMessagesCount(chatId))
                .success("chat.messages.unreadCount.fetched", Function.identity());
    }

}
