package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.webapi.dto.route.RouteTransitStepDto;

import java.util.List;

public record TravelGroupDetailsDto(

        Long id,
        TransportType transportType,
        String transportTypeLabel,
        Long activityId,
        String activityTitle,
        String fromLocation,
        String toLocation,
        Double fromLat,
        Double fromLon,
        Double toLat,
        Double toLon,
        Double distanceKm,
        Double savedEmissionKg,
        String duration,
        List<RouteTransitStepDto> transitSteps

) {}