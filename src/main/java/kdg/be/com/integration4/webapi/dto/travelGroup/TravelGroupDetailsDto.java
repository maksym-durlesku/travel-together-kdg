package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.RouteTransitStep;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;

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

        List<RouteTransitStep> transitSteps

) {

    public static TravelGroupDetailsDto fromTravelGroup(
            TravelGroup travelGroup
    ) {

        Route route = travelGroup.getRoute();

        String fromLocation = null;
        String toLocation = null;

        if (route != null
                && route.getLocationList() != null) {

            if (route.getLocationList().size() > 0) {
                fromLocation = route.getLocationList().get(0);
            }

            if (route.getLocationList().size() > 1) {
                toLocation = route.getLocationList().get(1);
            }
        }

        return new TravelGroupDetailsDto(

                travelGroup.getId(),

                travelGroup.getTransportType(),
                formatTransportType(
                        travelGroup.getTransportType()
                ),

                travelGroup.getActivity() != null
                        ? travelGroup.getActivity().getId()
                        : null,

                travelGroup.getActivity() != null
                        ? travelGroup.getActivity().getTitle()
                        : null,

                fromLocation,
                toLocation,

                route != null ? route.getFromLat() : null,
                route != null ? route.getFromLon() : null,

                route != null ? route.getToLat() : null,
                route != null ? route.getToLon() : null,

                route != null ? route.getDistanceKm() : null,

                route != null
                        ? route.getSavedEmissionKg()
                        : null,

                route != null
                        ? route.getDuration()
                        : null,

                route != null
                        ? route.getTransitSteps()
                        : List.of()
        );
    }

    private static String formatTransportType(
            TransportType transportType
    ) {

        if (transportType == null) {
            return "";
        }

        return switch (transportType) {

            case WALK -> "Walk";

            case CYCLE -> "Cycle";

            case PUBLIC_TRANSPORT ->
                    "Public Transport";

            case CARPOOL -> "Carpool";
        };
    }
}