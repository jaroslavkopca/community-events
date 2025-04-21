package cz.cvut.fel.infrastructure.dto.request.internal;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TokenRefreshRequestDTO {

    @NotNull
    private Long userId;

}
