package cz.cvut.fel.infrastructure.dto.kafka.events;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;

public record EventDeletedEvent(EventDTO eventDTO) {}
