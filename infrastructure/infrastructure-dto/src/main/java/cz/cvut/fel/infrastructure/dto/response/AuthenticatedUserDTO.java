package cz.cvut.fel.infrastructure.dto.response;

import java.util.List;

public record AuthenticatedUserDTO(Long userId, List<String> roles) {}
