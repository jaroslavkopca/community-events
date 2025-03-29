package cz.cvut.fel.infrastructure.dto.kafka.commands;

public record AddUserToChatCommand(String userId, String eventId) {}
