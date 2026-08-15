package kdg.be.com.integration4.service.google;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.RouteTransitStep;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.TransitStepDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RouteMapper {

    public void updateRoute(Route route,
                            RouteResponseDto googleRoute,
                            double distance,
                            double fromLat,
                            double fromLon,
                            double toLat,
                            double toLon,
                            TransportType transportType) {

        route.setDistanceKm(distance);

        route.setFromLat(fromLat);
        route.setFromLon(fromLon);
        route.setToLat(toLat);
        route.setToLon(toLon);
        route.setEncodedPolyline(googleRoute.polyline());
        route.setDuration(googleRoute.duration());

        setTransportTypeList(route, transportType);
        setLocationList(route, googleRoute.startAddress(), googleRoute.endAddress());
        setTransitSteps(route, googleRoute.transitSteps());
    }

    private void setTransportTypeList(Route route,
                                      TransportType transportType) {

        if (route.getTransportTypeList() == null) {
            route.setTransportTypeList(new ArrayList<>());
        } else {
            route.getTransportTypeList().clear();
        }

        route.getTransportTypeList().add(transportType);
    }

    private void setLocationList(Route route,
                                 String startAddress,
                                 String endAddress) {

        if (route.getLocationList() == null) {
            route.setLocationList(new ArrayList<>());
        } else {
            route.getLocationList().clear();
        }

        route.getLocationList().add(startAddress == null ? "" : startAddress);
        route.getLocationList().add(endAddress == null ? "" : endAddress);
    }

    private void setTransitSteps(Route route,
                                 List<TransitStepDto> transitDtos) {

        if (route.getTransitSteps() == null) {
            route.setTransitSteps(new ArrayList<>());
        } else {
            route.getTransitSteps().clear();
        }

        if (transitDtos == null) {
            return;
        }

        for (TransitStepDto step : transitDtos) {

            route.getTransitSteps().add(
                    new RouteTransitStep(
                            step.travelMode(),
                            step.vehicle(),
                            step.line(),
                            step.departureStop(),
                            step.arrivalStop(),
                            step.duration(),
                            step.numStops(),
                            step.departureTime(),
                            step.arrivalTime()
                    )
            );
        }
    }
}