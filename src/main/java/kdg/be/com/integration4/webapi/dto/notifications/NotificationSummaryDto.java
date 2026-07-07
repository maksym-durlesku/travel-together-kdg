package kdg.be.com.integration4.webapi.dto.notifications;

import kdg.be.com.integration4.domain.Notification;

import java.util.List;

public record NotificationSummaryDto(Long count, List<Notification> notifications) {
}
