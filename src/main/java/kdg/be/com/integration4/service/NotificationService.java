package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.UnauthorizedActionException;
import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.repository.NotificationRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationDto;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationDtoMapper;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationSummaryDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationDtoMapper mapper;

    public NotificationService(
            NotificationRepository notificationRepository,
            AuthenticatedUserService authenticatedUserService,
            NotificationDtoMapper mapper
    ) {
        this.notificationRepository = notificationRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.mapper = mapper;
    }

    @Transactional
    public void createNotification(
            User user,
            String content,
            NotificationType type,
            String link
    ) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setContent(content);
        notification.setNotificationType(type);
        notification.setLink(link);
        notification.setReceivedAt(LocalDateTime.now());
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public Notification getUserNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found."
                        ));

        User currentUser =
                authenticatedUserService.getCurrentUser();

        if (!notification.getUser().getId()
                .equals(currentUser.getId())) {
            throw new UnauthorizedActionException(
                    "Not your notification."
            );
        }

        return notification;
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getUserNotifications(Long userId) {
        return notificationRepository.findAllByUserId(userId)
                .stream()
                .map(mapper::toNotificationDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Transactional(readOnly = true)
    public NotificationSummaryDto getNavbarNotifications(Long userId) {
        List<Notification> unread =
                notificationRepository.findUnreadByUserId(userId);

        return new NotificationSummaryDto(
                (long) unread.size(),
                unread.stream().limit(5).toList()
        );
    }

    @Transactional(readOnly = true)
    public NotificationSummaryDto
    getNavbarNotificationsForCurrentUser() {
        User currentUser =
                authenticatedUserService.getCurrentUser();

        return getNavbarNotifications(currentUser.getId());
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification =
                notificationRepository.findById(notificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found."
                                ));

        notification.setRead(true);
    }

    @Transactional
    public void markAllAsRead() {
        User currentUser =
                authenticatedUserService.getCurrentUser();

        List<Notification> notifications =
                notificationRepository.findAllByUserId(
                        currentUser.getId()
                );

        for (Notification notification : notifications) {
            notification.setRead(true);
        }
    }

    @Transactional
    public void deleteNotification(Long id) {
        Notification notification =
                notificationRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found."
                                ));

        User currentUser =
                authenticatedUserService.getCurrentUser();

        if (!notification.getUser().getId()
                .equals(currentUser.getId())) {
            throw new UnauthorizedActionException(
                    "Not your notification."
            );
        }

        notificationRepository.delete(notification);
    }

    @Transactional
    public void deleteAllNotifications() {
        User currentUser =
                authenticatedUserService.getCurrentUser();

        notificationRepository.deleteAllNotificationsByUserId(
                currentUser.getId()
        );
    }
}