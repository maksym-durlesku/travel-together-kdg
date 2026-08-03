package kdg.be.com.integration4.webapi.dto.activity;


import java.time.LocalDateTime;

public record ActivityDto(
        Long id,
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime,
        boolean verified,
        double latitude,
        double longitude,
        String locationLabel
)
{ }