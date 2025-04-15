package cz.cvut.fel.infrastructure.dto.kafka.events;

import cz.cvut.fel.infrastructure.dto.model.UserDTO;

public record UserStatusUpdatedEvent(UserDTO userDTO, String status) {}
