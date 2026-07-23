package kdg.be.com.integration4.webapi.dto.googlemaps.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GoogleRouteDto(
        List<GoogleLegDto> legs,

        @JsonProperty("overview_polyline")
        GooglePolylineDto overviewPolyline
) {
}