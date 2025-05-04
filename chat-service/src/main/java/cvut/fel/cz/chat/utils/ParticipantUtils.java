package cvut.fel.cz.chat.utils;

import cvut.fel.cz.chat.model.ChatParticipant;
import cz.cvut.fel.infrastructure.dto.utils.SecurityUtils;

public class ParticipantUtils {

    public static ChatParticipant getCurrentChatParticipant() {
        return new ChatParticipant(SecurityUtils.getUserId(), SecurityUtils.getUsername());
    }
}
