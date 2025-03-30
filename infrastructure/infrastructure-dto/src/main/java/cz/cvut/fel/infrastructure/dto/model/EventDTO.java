package cz.cvut.fel.infrastructure.dto.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventDTO {

    private Long id;
    private String title;
    private String description;
    private Double latitude;
    private Double longitude;
    private Long organizerId;
    private List<Long> participantIds;
    private Long eventCategoryId;
    private String eventStatus;
    private String eventVisibility;

}
