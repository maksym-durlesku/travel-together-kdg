package kdg.be.com.integration4.webapi.dto.travelGroup;

import java.time.LocalDateTime;

public record TravelGroupMessageDto(
        Long id,
        String content,
        String senderName,
        Long senderId,
        LocalDateTime sentAt
) {}