package cz.cvut.fel.infrastructure.dto.kafka.events;

import java.time.Instant;

public record JoinValidatedEvent(String userId, String eventId, boolean isValid, Instant timestamp) {}
