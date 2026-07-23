package kdg.be.com.integration4.webapi.dto.googlemaps.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GoogleStepDto(
        @JsonProperty("travel_mode")
        String travelMode,

        GoogleTextValueDto duration,

        @JsonProperty("transit_details")
        GoogleTransitDetailsDto transitDetails
) {
}