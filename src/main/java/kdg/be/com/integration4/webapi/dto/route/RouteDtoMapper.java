package kdg.be.com.integration4.webapi.dto.route;

import kdg.be.com.integration4.domain.Route;
import org.springframework.stereotype.Component;

@Component
public class RouteDtoMapper {

    public RouteDto toDto(Route route) {

        return new RouteDto(
                route.getId(),
                route.getDistanceKm(),
                route.getBaselineEmissionKg(),
                route.getActualEmissionKg(),
                route.getSavedEmissionKg(),
                route.getDuration(),
                route.getLocationList(),
                route.getTimeList(),
                route.getTransportTypeList()
                        .stream()
                        .map(Enum::name)
                        .toList(),
                route.getTransitSteps()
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
        );
    }
}