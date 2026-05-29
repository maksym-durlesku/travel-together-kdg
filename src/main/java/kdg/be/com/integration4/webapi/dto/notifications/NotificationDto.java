package kdg.be.com.integration4.webapi.dto.notifications;

import java.time.LocalDateTime;

public record NotificationDto(Long id,
                              String content,
                              String type,
                              LocalDateTime receivedAt,
                              boolean read,
                              String link) {

}
