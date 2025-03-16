package cvut.fel.cz.core.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends AbstractUser {

    @Column(nullable = false)
    private boolean isOrganizing = false;

    @OneToOne(mappedBy = "organizer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Event organizedEvent;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Contact> contactList;

    @Transient
    private Location location;

}
