package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.DTO.UserDTO;
import cvut.fel.cz.core.model.User;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting {@link User} entities to {@link UserDTO} objects and vice versa.
 */
@Component
public class UserMapper extends GenericMapper<User, UserDTO> {

    @Override
    public UserDTO toDTO(User user, Class<UserDTO> dtoClass) {
        return super.toDTO(user, dtoClass);
    }

    @Override
    public User toEntity(UserDTO dto, Class<User> entityClass) {
        return super.toEntity(dto, entityClass);
    }

}
