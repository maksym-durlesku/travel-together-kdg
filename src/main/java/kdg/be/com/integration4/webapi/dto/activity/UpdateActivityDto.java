package kdg.be.com.integration4.webapi.dto.activity;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record UpdateActivityDto(

        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(min = 5, max = 500, message = "Description must be between 5 and 500 characters")
        String description,

//        @NotNull(message = "Latitude coordinates are required")
//        double latitude,
//
//        @NotNull(message = "Longitude coordinates are required")
//        double longitude,
//
//        @NotNull(message = "Longitude label is required")
//        String locationLabel,

        @NotNull(message = "Longitude label is required")
        SuggestedLocationDto location,

        @NotNull(message = "Start time is required")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        LocalDateTime endTime,

        @NotNull(message = "Verified flag is required")
        Boolean verified
) {}