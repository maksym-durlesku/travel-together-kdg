package kdg.be.com.integration4.domain;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RouteTransitStep {

    private String mode;
    private String vehicle;
    private String line;
    private String departureStop;
    private String arrivalStop;
    private String duration;
    private Integer stops;
    private String departureTime;
    private String arrivalTime;
}