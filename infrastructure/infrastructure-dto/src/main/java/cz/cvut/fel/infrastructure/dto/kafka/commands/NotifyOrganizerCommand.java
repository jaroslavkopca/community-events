package cz.cvut.fel.infrastructure.dto.kafka.commands;

public record NotifyOrganizerCommand(String userId, String eventId) {}
