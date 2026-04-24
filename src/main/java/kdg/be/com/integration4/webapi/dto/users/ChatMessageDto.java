package kdg.be.com.integration4.webapi.dto.users;

import java.time.LocalDateTime;

public record ChatMessageDto(
        Long id,
        String content,
        String senderName,
        Long senderId,
        LocalDateTime sentAt
) {}