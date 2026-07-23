package kdg.be.com.integration4.webapi.dto.googlemaps.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GoogleLegDto(
        GoogleTextValueDto distance,
        GoogleTextValueDto duration,

        @JsonProperty("start_address")
        String startAddress,

        @JsonProperty("end_address")
        String endAddress,

        List<GoogleStepDto> steps
) {
}