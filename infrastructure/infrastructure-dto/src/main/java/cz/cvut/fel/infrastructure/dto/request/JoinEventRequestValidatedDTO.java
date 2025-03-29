package cz.cvut.fel.infrastructure.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class JoinEventRequestValidatedDTO {

    private String userId;
    private String eventId;
    private boolean validated;

}
