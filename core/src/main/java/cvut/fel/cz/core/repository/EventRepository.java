package cvut.fel.cz.core.repository;

import cvut.fel.cz.core.model.AbstractUser;
import cvut.fel.cz.core.model.Event;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends GenericRepository<Event>{

    Optional<Event> findEventByOrganizer(AbstractUser user);

    Optional<Event> findByOrganizerId(Long organizerId);

}
