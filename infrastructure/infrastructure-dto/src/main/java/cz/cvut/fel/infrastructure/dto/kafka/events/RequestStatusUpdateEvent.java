package cz.cvut.fel.infrastructure.dto.kafka.events;

import cz.cvut.fel.infrastructure.dto.model.RequestDTO;

public record RequestStatusUpdateEvent (RequestDTO requestDTO, String status) {}
