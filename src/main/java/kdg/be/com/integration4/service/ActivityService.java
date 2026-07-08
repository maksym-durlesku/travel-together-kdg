package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.domain.*;
import kdg.be.com.integration4.domain.enums.ActivityTimeFilter;
import kdg.be.com.integration4.domain.enums.ActivityVerificationFilter;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.repository.*;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final TravelGroupMessageRepository travelGroupMessageRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationRepository notificationRepository;
    private final RouteRepository routeRepository;

    public ActivityService(ActivityRepository activityRepository,
                           TravelGroupRepository travelGroupRepository,
                           TravelGroupMemberRepository travelGroupMemberRepository,
                           TravelGroupMessageRepository travelGroupMessageRepository,
                           AuthenticatedUserService authenticatedUserService,
                           NotificationRepository notificationRepository,
                           RouteRepository routeRepository) {
        this.activityRepository = activityRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.travelGroupMessageRepository = travelGroupMessageRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.notificationRepository = notificationRepository;
        this.routeRepository = routeRepository;
    }

    public List<Activity> getAllActivities() {
        return activityRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Activity> getFilteredActivities(String search,
                                                ActivityVerificationFilter verification,
                                                ActivityTimeFilter time,
                                                boolean mine,
                                                Long currentUserId) {
        LocalDateTime now = LocalDateTime.now();

        String cleanSearch = search == null ? "" : search.trim().toLowerCase();

        ActivityVerificationFilter verificationFilter = verification == null
                ? ActivityVerificationFilter.ALL
                : verification;

        ActivityTimeFilter timeFilter = time == null
                ? ActivityTimeFilter.ALL
                : time;

        return activityRepository.findAll()
                .stream()
                .filter(activity -> matchesSearch(activity, cleanSearch))
                .filter(activity -> matchesVerification(activity, verificationFilter))
                .filter(activity -> matchesTime(activity, timeFilter, now))
                .filter(activity -> matchesCreator(activity, mine, currentUserId))
                .sorted(Comparator.comparing(Activity::getStartTime))
                .toList();
    }

    private boolean matchesSearch(Activity activity, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }

        return containsIgnoreCase(activity.getTitle(), search)
                || containsIgnoreCase(activity.getDescription(), search)
                || containsIgnoreCase(activity.getLocationLabel(), search);
    }

    private boolean matchesVerification(Activity activity, ActivityVerificationFilter verificationFilter) {
        return switch (verificationFilter) {
            case VERIFIED -> activity.isVerified();
            case UNVERIFIED -> !activity.isVerified();
            case ALL -> true;
        };
    }

    private boolean matchesTime(Activity activity, ActivityTimeFilter timeFilter, LocalDateTime now) {
        if (activity.getStartTime() == null) {
            return false;
        }

        return switch (timeFilter) {
            case UPCOMING -> activity.getStartTime().isAfter(now);
            case PAST -> !activity.getStartTime().isAfter(now);
            case ALL -> true;
        };
    }

    private boolean matchesCreator(Activity activity, boolean mine, Long currentUserId) {
        if (!mine) {
            return true;
        }

        return activity.getCreator() != null
                && activity.getCreator().getId() != null
                && activity.getCreator().getId().equals(currentUserId);
    }

    private boolean containsIgnoreCase(String value, String search) {
        return value != null && value.toLowerCase().contains(search);
    }

    @Transactional
    public Activity getActivityById(Long id) {
        return activityRepository.findByIdWithCreator(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));
    }

    @Transactional
    public Activity createActivity(String title,
                                   String description,
                                   double latitude,
                                   double longitude,
                                   String locationLabel,
                                   LocalDateTime startTime,
                                   LocalDateTime endTime,
                                   boolean verified) {

        User creator = authenticatedUserService.getCurrentUser();

        boolean finalVerified = false;

        if (creator.getUserRole() == UserRole.ADMIN ||
                creator.getUserRole() == UserRole.SUPER_ADMIN ||
                creator.getUserRole() == UserRole.MODERATOR) {

            finalVerified = verified;
        }

        Activity activity = new Activity();
        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLatitude(latitude);
        activity.setLongitude(longitude);
        activity.setLocationLabel(locationLabel);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setVerified(finalVerified);
        activity.setCreatedAt(LocalDateTime.now());
        activity.setCreator(creator);

        return activityRepository.save(activity);
    }

    @Transactional
    @PreAuthorize("@authorizationService.canUpdateActivity(@authenticatedUserService.getCurrentCustomUser().userId, #activityId)")
    public Activity updateActivity(Long activityId,
                                   String title,
                                   String description,
                                   double latitude,
                                   double longitude,
                                   String locationLabel,
                                   LocalDateTime startTime,
                                   LocalDateTime endTime,
                                   boolean verified) {

        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        boolean wasVerified = activity.isVerified();

        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLatitude(latitude);
        activity.setLongitude(longitude);
        activity.setLocationLabel(locationLabel);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setVerified(verified);

        Activity savedActivity = activityRepository.save(activity);

        notifyCreatorIfActivityWasVerified(savedActivity, wasVerified, verified);

        return savedActivity;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
    public List<Activity> getPendingVerificationActivities() {
        return activityRepository.findUnverifiedActivitiesWithCreator();
    }

    @Transactional
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
    public Activity updateVerified(Long activityId, boolean verified) {

        Activity activity = activityRepository.findByIdWithCreator(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        boolean wasVerified = activity.isVerified();
        activity.setVerified(verified);

        Activity savedActivity = activityRepository.save(activity);

        notifyCreatorIfActivityWasVerified(savedActivity, wasVerified, verified);

        return savedActivity;
    }

    @Transactional
    @PreAuthorize("@authorizationService.canDeleteActivity(#id)")
    public void deleteActivity(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));
        List<TravelGroup> travelGroups = travelGroupRepository.findByActivityId(id);

        for (TravelGroup travelGroup : travelGroups) {
            Route route = travelGroup.getRoute();

            travelGroupMessageRepository.deleteAllByTravelGroup_Id(travelGroup.getId());
            travelGroupMemberRepository.deleteAllByTravelGroup_Id(travelGroup.getId());
            travelGroupRepository.delete(travelGroup);

            if (route != null) {
                routeRepository.delete(route);
            }
        }

        activityRepository.delete(activity);
    }

    @Transactional(readOnly = true)
    public List<Activity> getActivitiesCreatedByUser(Long userId) {
        return activityRepository.findAllByCreatorId(userId);
    }

    private void notifyCreatorIfActivityWasVerified(Activity activity,
                                                    boolean wasVerified,
                                                    boolean isVerifiedNow) {

        if (wasVerified || !isVerifiedNow || activity.getCreator() == null) {
            return;
        }

        Notification notification = new Notification();

        notification.setUser(activity.getCreator());

        notification.setContent(
                "Your activity \"" + activity.getTitle() + "\" was verified."
        );

        notification.setNotificationType(NotificationType.MESSAGE);

        notification.setLink(
                "/activities/" + activity.getId()
        );

        notification.setReceivedAt(LocalDateTime.now());

        notification.setRead(false);

        notificationRepository.save(notification);
    }
}