package cvut.fel.cz.core.repository;

import cvut.fel.cz.core.model.User;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends GenericRepository<User> {

    Optional<User> findByUsername(String username);

    boolean existsUserByUsername(String username);

}

