package kdg.be.com.integration4.webapi.dto.notifications;

import kdg.be.com.integration4.domain.Notification;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class NotificationMapper {
    public NotificationDto toNotificationDto(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getContent(),
                n.getNotificationType().name(),
                n.getReceivedAt().format(DateTimeFormatter.ofPattern("dd.MM HH:mm")),
                n.isRead(),
                n.getLink()
        );
    }
}
