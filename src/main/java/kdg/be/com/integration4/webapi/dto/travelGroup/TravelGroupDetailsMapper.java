package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.webapi.dto.route.RouteTransitStepDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TravelGroupDetailsMapper {

    public TravelGroupDetailsDto toTravelGroupDetailsDto(TravelGroup travelGroup) {

        Route route = travelGroup.getRoute();

        String fromLocation = null;
        String toLocation = null;

        if (route != null && route.getLocationList() != null) {
            if (!route.getLocationList().isEmpty()) {
                fromLocation = route.getLocationList().getFirst();
            }
            if (route.getLocationList().size() > 1) {
                toLocation = route.getLocationList().get(1);
            }
        }

        return new TravelGroupDetailsDto(
                travelGroup.getId(),
                travelGroup.getTransportType(),
                formatTransportType(travelGroup.getTransportType()),
                travelGroup.getActivity() != null ? travelGroup.getActivity().getId() : null,
                travelGroup.getActivity() != null ? travelGroup.getActivity().getTitle() : null,
                fromLocation,
                toLocation,
                route != null ? route.getFromLat() : null,
                route != null ? route.getFromLon() : null,
                route != null ? route.getToLat() : null,
                route != null ? route.getToLon() : null,
                route != null ? route.getDistanceKm() : null,
                route != null ? route.getSavedEmissionKg() : null,
                route != null ? route.getDuration() : null,
                route != null
                        ? route.getTransitSteps()
                        .stream()
                        .map(step -> new RouteTransitStepDto(
                                step.getMode(),
                                step.getVehicle(),
                                step.getLine(),
                                step.getDepartureStop(),
                                step.getArrivalStop(),
                                step.getDuration(),
                                step.getStops(),
                                step.getDepartureTime(),
                                step.getArrivalTime()
                        ))
                        .toList()
                        : List.of()
        );
    }

    private String formatTransportType(TransportType transportType) {
        if (transportType == null) {
            return "";
        }

        return switch (transportType) {
            case WALK -> "Walk";
            case CYCLE -> "Cycle";
            case PUBLIC_TRANSPORT -> "Public Transport";
            case CARPOOL -> "Carpool";
        };
    }
}