package cvut.fel.cz.core.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends AbstractUser {

    @Column(nullable = false)
    private boolean isOrganizing = false;

    @OneToOne(mappedBy = "organizer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Event organizedEvent;

    @OneToOne(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private ContactList contactList;

    @Transient
    private Location location;

}
