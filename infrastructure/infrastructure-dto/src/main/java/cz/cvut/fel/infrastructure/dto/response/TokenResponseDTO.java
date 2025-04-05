package cz.cvut.fel.infrastructure.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Represents a full OAuth2 response with token, type, expiry and roles.
 */
@Data
@AllArgsConstructor
public class TokenResponseDTO {
    
    private String access_token;
    private String token_type;
    private int expires_in;
    private List<String> roles;

}
