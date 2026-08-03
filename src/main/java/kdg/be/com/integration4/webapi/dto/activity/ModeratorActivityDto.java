package kdg.be.com.integration4.webapi.dto.activity;

import kdg.be.com.integration4.domain.Activity;

import java.time.LocalDateTime;

public record ModeratorActivityDto(
        Long id,
        String title,
        String description,
        String locationLabel,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String creatorName,
        String creatorEmail,
        boolean verified
) {}