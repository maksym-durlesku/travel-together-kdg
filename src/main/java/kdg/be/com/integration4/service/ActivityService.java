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
    public List<Activity> getFilteredActivities(String search, ActivityVerificationFilter verification, ActivityTimeFilter time, boolean mine, Long currentUserId) {
        String cleanSearch = search == null ? "" : search.trim().toLowerCase();
        Boolean verified = null;
        if (verification == ActivityVerificationFilter.VERIFIED) {
            verified = true;
        }
        if (verification == ActivityVerificationFilter.UNVERIFIED) {
            verified = false;
        }
        boolean upcoming = time == ActivityTimeFilter.UPCOMING;
        boolean past = time == ActivityTimeFilter.PAST;
        return activityRepository.findFilteredActivities(
                cleanSearch,
                verified,
                mine ? currentUserId : null,
                upcoming,
                past,
                LocalDateTime.now()
        );
    }

    @Transactional(readOnly = true)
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
    @PreAuthorize("@authorizationService.canUpdateActivity(@authenticatedUserService.getCurrentUser(), #activityId)")
    public Activity updateActivity(Long activityId,
                                   String title,
                                   String description,
                                   double latitude,
                                   double longitude,
                                   String locationLabel,
                                   LocalDateTime startTime,
                                   LocalDateTime endTime,
                                   boolean verified) {

        Activity activity = activityRepository.findById(activityId).orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        boolean wasVerified = activity.isVerified();

        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLatitude(latitude);
        activity.setLongitude(longitude);
        activity.setLocationLabel(locationLabel);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        User currentUser = authenticatedUserService.getCurrentUser();

        if (currentUser.getUserRole() == UserRole.ADMIN
                || currentUser.getUserRole() == UserRole.MODERATOR
                || currentUser.getUserRole() == UserRole.SUPER_ADMIN) {

            activity.setVerified(verified);
        }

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
    public void updateVerified(Long activityId, boolean verified) {

        Activity activity = activityRepository.findByIdWithCreator(activityId).orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        boolean wasVerified = activity.isVerified();
        activity.setVerified(verified);

        Activity savedActivity = activityRepository.save(activity);

        notifyCreatorIfActivityWasVerified(savedActivity, wasVerified, verified);

    }

    @Transactional
    @PreAuthorize("@authorizationService.canDeleteActivity(#id)")
    public void deleteActivity(Long id) {
        Activity activity = activityRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Activity not found."));
        List<Long> routeIds = travelGroupRepository.findRouteIdsByActivityId(id);

        travelGroupMessageRepository.deleteAllByActivityId(id);
        travelGroupMemberRepository.deleteAllByActivityId(id);
        travelGroupRepository.deleteAllByActivityId(id);

        if (!routeIds.isEmpty()) {
            routeRepository.deleteTimesByRouteIds(routeIds);
            routeRepository.deleteTransportTypesByRouteIds(routeIds);
            routeRepository.deleteLocationsByRouteIds(routeIds);
            routeRepository.deleteTransitStepsByRouteIds(routeIds);
            routeRepository.deleteAllByIds(routeIds);
        }

        activityRepository.delete(activity);
    }

    private void notifyCreatorIfActivityWasVerified(Activity activity,
                                                    boolean wasVerified,
                                                    boolean isVerifiedNow) {

        if (wasVerified || !isVerifiedNow || activity.getCreator() == null) {
            return;
        }

        Notification notification = new Notification();
        notification.setUser(activity.getCreator());
        notification.setContent("Your activity \"" + activity.getTitle() + "\" was verified.");
        notification.setNotificationType(NotificationType.MESSAGE);
        notification.setLink("/activities/" + activity.getId());
        notification.setReceivedAt(LocalDateTime.now());
        notification.setRead(false);
        notificationRepository.save(notification);
    }
}