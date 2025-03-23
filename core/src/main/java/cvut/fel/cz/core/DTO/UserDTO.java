package cvut.fel.cz.core.DTO;

import cvut.fel.cz.core.model.enums.UserRole;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserDTO{

    private Long id;
    private String username;
    private String email;
    private UserRole role;

}
