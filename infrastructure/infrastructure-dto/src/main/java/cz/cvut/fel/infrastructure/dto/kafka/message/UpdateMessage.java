package cz.cvut.fel.infrastructure.dto.kafka.message;

public record UpdateMessage(String type, String topic, Object payload) {}
