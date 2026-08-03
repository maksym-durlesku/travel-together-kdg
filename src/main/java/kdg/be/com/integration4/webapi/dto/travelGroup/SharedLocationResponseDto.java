package kdg.be.com.integration4.webapi.dto.travelGroup;

import java.time.LocalDateTime;

public record SharedLocationResponseDto(
        Long userId,
        String userName,
        Double latitude,
        Double longitude,
        LocalDateTime sharedAt
) {
}