package kdg.be.com.integration4.webapi.dto.notifications;

import kdg.be.com.integration4.domain.Notification;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class NotificationDtoMapper {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM HH:mm");
    public NotificationDto toNotificationDto(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getContent(),
                notification.getNotificationType().name(),
                notification.getReceivedAt().format(FORMATTER),
                notification.isRead(),
                notification.getLink()
        );
    }
}