package cz.cvut.fel.infrastructure.dto.model;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserDTO{

    private Long id;
    @NotNull
    private String username;
    private String avatarUrl;
    private String email;
    private List<String> roles;
    private String status;

    private Double latitude;
    private Double longitude;

}
