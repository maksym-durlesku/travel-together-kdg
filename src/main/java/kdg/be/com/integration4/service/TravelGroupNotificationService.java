package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.repository.NotificationRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TravelGroupNotificationService {

    private final NotificationRepository notificationRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public TravelGroupNotificationService(NotificationRepository notificationRepository,
                                          TravelGroupMemberRepository travelGroupMemberRepository) {
        this.notificationRepository = notificationRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
    }

    public void notifyGroupMembers(TravelGroup travelGroup, User actor, String content) {
        String link = "/travel-groups/" + travelGroup.getId();
        LocalDateTime receivedAt = LocalDateTime.now();

        notificationRepository.insertMessageNotificationsForGroup(
                travelGroup.getId(),
                actor.getId(),
                content,
                link,
                receivedAt
        );

        if (shouldNotifyCreatorSeparately(travelGroup, actor)) {
            Notification notification = new Notification();
            notification.setUser(travelGroup.getCreator());
            notification.setContent(content);
            notification.setNotificationType(NotificationType.MESSAGE);
            notification.setLink(link);
            notification.setReceivedAt(receivedAt);
            notification.setRead(false);
            notificationRepository.save(notification);
        }
    }

    private boolean shouldNotifyCreatorSeparately(TravelGroup travelGroup, User actor) {
        return travelGroup.getCreator() != null
                && travelGroup.getCreator().getId() != null
                && actor != null
                && actor.getId() != null
                && !travelGroup.getCreator().getId().equals(actor.getId())
                && !travelGroupMemberRepository.isUserInGroup(
                travelGroup.getCreator().getId(),
                travelGroup.getId()
        );
    }
}
