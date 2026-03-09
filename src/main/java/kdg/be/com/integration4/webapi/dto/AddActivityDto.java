package kdg.be.com.integration4.webapi.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record AddActivityDto(

        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(min = 5, max = 500, message = "Description must be between 5 and 500 characters")
        String description,

        @NotNull(message = "Location is required")
        @Positive(message = "Location ID must be positive")
        Long locationId,

        @NotNull(message = "Start time is required")
        @Future(message = "Start time must be in the future")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        @Future(message = "End time must be in the future")
        LocalDateTime endTime,

        @NotNull(message = "Verified flag is required")
        Boolean verified,

        @NotNull(message = "Creator is required")
        @Positive(message = "Creator ID must be positive")
        Long creatorId
) {}