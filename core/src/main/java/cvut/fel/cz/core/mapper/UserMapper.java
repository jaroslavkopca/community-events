package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.model.User;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting {@link User} entities to {@link UserDTO} objects and vice versa.
 */
@Component
public class UserMapper extends GenericMapper<User, UserDTO> {

    @Resource
    private PasswordEncoder passwordEncoder;

    public UserDTO toDTO(User user) {
        UserDTO userDTO = super.toDTO(user, UserDTO.class);
        userDTO.setLatitude(user.getLocation().getLatitude());
        userDTO.setLongitude(user.getLocation().getLongitude());
        userDTO.setRole(String.valueOf(user.getRoles().getFirst()));

        return userDTO;
    }

    public User toEntity(UserDTO dto) {
        return super.toEntity(dto, User.class);
    }

    public List<UserDTO> toDTOList(List<User> userList) {
        return super.toDTOList(userList, UserDTO.class);
    }

    public List<User> toEntityList(List<UserDTO> dtoList) {
        return super.toEntityList(dtoList, User.class);
    }

}
