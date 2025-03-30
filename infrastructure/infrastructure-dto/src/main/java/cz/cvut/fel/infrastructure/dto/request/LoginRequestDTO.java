package cz.cvut.fel.infrastructure.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginRequestDTO {

    public LoginRequestDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }

    private String username;
    private String password;

}
