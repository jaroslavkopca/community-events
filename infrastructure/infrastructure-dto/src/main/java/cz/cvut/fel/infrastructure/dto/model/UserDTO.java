package cz.cvut.fel.infrastructure.dto.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserDTO{

    private Long id;
    private String username;
    private String email;
    private String role;

}
