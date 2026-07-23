package kdg.be.com.integration4.webapi.dto.googlemaps.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GoogleTransitDetailsDto(
        GoogleLineDto line,

        @JsonProperty("departure_stop")
        GoogleStopDto departureStop,

        @JsonProperty("arrival_stop")
        GoogleStopDto arrivalStop,

        @JsonProperty("num_stops")
        Integer numStops,

        @JsonProperty("departure_time")
        GoogleTimeDto departureTime,

        @JsonProperty("arrival_time")
        GoogleTimeDto arrivalTime
) {
}