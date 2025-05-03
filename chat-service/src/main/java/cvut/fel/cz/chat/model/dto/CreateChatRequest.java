package cvut.fel.cz.chat.model.dto;

import java.util.List;

// CreateChatRequest.java
public record CreateChatRequest(List<Long> participantIds) {}
