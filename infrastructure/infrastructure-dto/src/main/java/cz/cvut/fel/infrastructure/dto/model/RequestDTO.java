package cz.cvut.fel.infrastructure.dto.model;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class RequestDTO {

    private Long id;

    private String type;

    private Long requesterId;
    private String requesterName;

    private Long recipientId;
    private String recipientName;

    private Long eventId;
    private String eventTitle;

    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;

}
