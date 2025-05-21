package cvut.fel.cz.chat.model.dto;

import java.util.List;

public record InitChatRequest(List<Long> participantIds) {}
