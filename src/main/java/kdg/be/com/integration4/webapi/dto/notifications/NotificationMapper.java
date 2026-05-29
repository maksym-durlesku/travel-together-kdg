package kdg.be.com.integration4.webapi.dto.notifications;

import kdg.be.com.integration4.domain.Notification;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface NotificationMapper {
    NotificationDto toNotificationDto(Notification notification);
}
