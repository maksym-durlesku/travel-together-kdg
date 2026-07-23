package kdg.be.com.integration4.webapi.dto.googlemaps.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GoogleLineDto(
        @JsonProperty("short_name")
        String shortName,

        GoogleVehicleDto vehicle
) {
}