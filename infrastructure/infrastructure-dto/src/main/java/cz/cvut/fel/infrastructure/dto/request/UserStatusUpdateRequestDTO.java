package cz.cvut.fel.infrastructure.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserStatusUpdateRequestDTO {

    private String status;
    private Double latitude;
    private Double longitude;

}
