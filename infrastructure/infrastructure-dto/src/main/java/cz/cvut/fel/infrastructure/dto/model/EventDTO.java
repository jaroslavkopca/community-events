package cz.cvut.fel.infrastructure.dto.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventDTO {

    private Long id;
    private String title;
    private String description;
    private Double latitude;
    private Double longitude;
    private Long organizerId;
    private List<Long> participantIds;
    private String category;
    private String status;
    private String eventVisibility;

}
