package cvut.fel.cz.core.DTO;

import cvut.fel.cz.core.model.enums.EventStatus;
import cvut.fel.cz.core.model.enums.EventVisibility;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventDTO {

    private Long id;
    private String eventName;
    private String location;
    private Long organizerId;
    private List<Long> participantIds;
    private Long eventCategoryId;
    private EventStatus eventStatus;
    private EventVisibility eventVisibility;

}
