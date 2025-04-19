package cz.cvut.fel.infrastructure.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EventCreateRequest {

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private Double latitude;

    @NotNull
    private Double longitude;

    @NotNull
    private String eventCategory;

    private String eventVisibility;

}
