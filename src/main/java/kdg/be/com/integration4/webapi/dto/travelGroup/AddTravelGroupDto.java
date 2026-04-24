package kdg.be.com.integration4.webapi.dto.travelGroup;

import jakarta.validation.constraints.NotNull;
import kdg.be.com.integration4.domain.enums.TransportType;

public record AddTravelGroupDto(

        @NotNull(message = "Transport type is required")
        TransportType transportType,

        @NotNull(message = "Activity is required")
        Long activityId

) {}