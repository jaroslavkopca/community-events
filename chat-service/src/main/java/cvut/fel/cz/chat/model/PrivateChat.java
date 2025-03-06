package cvut.fel.cz.chat.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PRIVATE")
public class PrivateChat extends Chat {
    private Long user1Id;
    private Long user2Id;
}

