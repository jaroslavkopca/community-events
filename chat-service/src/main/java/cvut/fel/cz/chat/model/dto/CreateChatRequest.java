package cvut.fel.cz.chat.model.dto;

import java.util.List;

public record CreateChatRequest(List<Long> participantIds) {}
