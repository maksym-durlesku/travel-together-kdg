package kdg.be.com.integration4.service.google;

import kdg.be.com.integration4.domain.enums.TransportType;
import org.springframework.stereotype.Component;

@Component
public class GoogleTransportMapper {

    public String toGoogleMode(TransportType transportType) {

        return switch (transportType) {
            case WALK -> "walking";
            case CYCLE -> "bicycling";
            case PUBLIC_TRANSPORT -> "transit";
            case CARPOOL -> "driving";
        };
    }
}