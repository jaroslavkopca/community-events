package cvut.fel.cz.chat.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import java.util.List;

@Entity
@DiscriminatorValue("GROUP")
public class GroupChat extends Chat {
    private Long eventId;
    @ElementCollection
    private List<Long> participantIds;
}

