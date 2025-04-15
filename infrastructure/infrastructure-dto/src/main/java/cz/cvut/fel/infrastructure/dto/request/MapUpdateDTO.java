package cz.cvut.fel.infrastructure.dto.request;


public record MapUpdateDTO(String type, Long id, double lat, double lng, String status) {}
