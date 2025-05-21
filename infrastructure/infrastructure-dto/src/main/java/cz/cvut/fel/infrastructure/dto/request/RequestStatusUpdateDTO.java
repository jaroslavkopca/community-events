package cz.cvut.fel.infrastructure.dto.request;

import lombok.Data;

@Data
public class RequestStatusUpdateDTO {
    private Long requestId;
    private String status;
}
