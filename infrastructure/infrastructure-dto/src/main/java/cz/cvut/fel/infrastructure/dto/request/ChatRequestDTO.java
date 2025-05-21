package cz.cvut.fel.infrastructure.dto.request;

import java.util.List;
import lombok.Data;

@Data
public class ChatRequestDTO {
    private Long eventId;
    private List<Long> userIds;
}
