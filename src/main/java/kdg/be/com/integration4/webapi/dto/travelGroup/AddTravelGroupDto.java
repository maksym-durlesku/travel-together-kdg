package kdg.be.com.integration4.webapi.dto.travelGroup;

import jakarta.validation.constraints.*;
import kdg.be.com.integration4.domain.enums.TransportType;

public record AddTravelGroupDto(

        @NotNull(message = "Transport type is required")
        TransportType transportType,

        @NotNull(message = "Activity is required")
        @Positive(message = "Activity ID must be positive")
        Long activityId,

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0")
        @DecimalMax(value = "90.0")
        Double fromLat,

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0")
        @DecimalMax(value = "180.0")
        Double fromLon

) {}