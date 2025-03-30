package cvut.fel.cz.core.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class Location {

    @Embedded
    private Address address;
    private Double latitude;
    private Double longitude;

}
