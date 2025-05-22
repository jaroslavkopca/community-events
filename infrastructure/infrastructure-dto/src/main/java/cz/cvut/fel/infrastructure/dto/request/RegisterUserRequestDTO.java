package cz.cvut.fel.infrastructure.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterUserRequestDTO {

    @NotBlank
    @Email
    private String email;

    @NotBlank @Size(min = 3, max = 30)
    private String username;

    @NotBlank
    private String name;

    @NotBlank
    private String surname;

    @NotBlank @Size(min = 8)
    private String password;

}
