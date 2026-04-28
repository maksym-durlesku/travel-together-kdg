package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.UserRole;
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
    private final UserRepository userRepository;

    public ActivityService(ActivityRepository activityRepository,
                           TravelGroupRepository travelGroupRepository,
                           TravelGroupMemberRepository travelGroupMemberRepository,
                           TravelGroupMessageRepository travelGroupMessageRepository,
                           AuthenticatedUserService authenticatedUserService,
                           UserRepository userRepository) {
        this.activityRepository = activityRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.travelGroupMessageRepository = travelGroupMessageRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.userRepository = userRepository;
    }

    public List<Activity> getAllActivities() {
        return activityRepository.findAll();
    }

    @Transactional
    public Activity getActivityById(Long id) {
        return activityRepository.findByIdWithCreator(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));
    }

    @Transactional
    public Activity createActivity(String title,
                                   String description,
                                   double latitude,
                                   double longitude,
                                   String locationLabel,
                                   LocalDateTime startTime,
                                   LocalDateTime endTime,
                                   boolean verified,
                                   LocalDateTime createdAt) {

        User creator = authenticatedUserService.getCurrentUser();

        Activity activity = new Activity();
        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLatitude(latitude);
        activity.setLongitude(longitude);
        activity.setLocationLabel(locationLabel);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setVerified(verified);
        activity.setCreatedAt(LocalDateTime.now());
        activity.setCreator(creator);

        return activityRepository.save(activity);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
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
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));

        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLatitude(latitude);
        activity.setLongitude(longitude);
        activity.setLocationLabel(locationLabel);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setVerified(verified);

        return activityRepository.save(activity);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
    public Activity updateVerified(Long activityId, boolean verified) {

        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));

        activity.setVerified(verified);

        return activityRepository.save(activity);
    }

    @Transactional
    @PreAuthorize("@activityService.canModify(@authenticatedUserService.getCurrentCustomUser().userId, #id)")
    public void deleteActivity(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));

        List<TravelGroup> travelGroups = travelGroupRepository.findByActivityId(id);

        for (TravelGroup travelGroup : travelGroups) {
            travelGroupMessageRepository.deleteAllByTravelGroup_Id(travelGroup.getId());
            travelGroupMemberRepository.deleteAllByTravelGroup_Id(travelGroup.getId());
            travelGroupRepository.delete(travelGroup);
        }

        activityRepository.delete(activity);
    }

    public boolean canModify(Long userId, Long activityId) {
        User applicationUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (applicationUser.getUserRole() == UserRole.SUPER_ADMIN ||
                applicationUser.getUserRole() == UserRole.ADMIN ||
                applicationUser.getUserRole() == UserRole.MODERATOR) {
            return true;
        }

        Activity activity = activityRepository.findByIdWithCreator(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));

        return activity.getCreator() != null
                && activity.getCreator().getId().equals(userId);
    }

    @Transactional(readOnly = true)
    public List<Activity> getActivitiesCreatedByUser(Long userId) {
        return activityRepository.findAllByCreatorId(userId);
    }
}