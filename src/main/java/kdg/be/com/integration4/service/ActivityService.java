package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.Location;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.ActivityRepository;
import kdg.be.com.integration4.repository.LocationRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public ActivityService(ActivityRepository activityRepository,
                           UserRepository userRepository,
                           LocationRepository locationRepository,
                           TravelGroupRepository travelGroupRepository,
                           TravelGroupMemberRepository travelGroupMemberRepository) {
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
    }

    public List<Activity> getAllActivities() {
        return activityRepository.findAll();
    }

    @Transactional
    public Activity getActivityById(Long id) {
        return activityRepository.findByIdWithLocationAndCreator(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));
    }

    @Transactional
    public Activity createActivity(String title,
                                   String description,
                                   Long locationId,
                                   LocalDateTime startTime,
                                   LocalDateTime endTime,
                                   boolean verified,
                                   LocalDateTime createdAt,
                                   Long creatorId) {

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Location not found."));

        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new IllegalArgumentException("Creator not found."));

        Activity activity = new Activity();
        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLocation(location);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setVerified(verified);
        activity.setCreatedAt(createdAt);
        activity.setCreator(creator);

        return activityRepository.save(activity);
    }

    @Transactional
    public Activity updateActivity(Long activityId,
                                   String title,
                                   String description,
                                   Long locationId,
                                   LocalDateTime startTime,
                                   LocalDateTime endTime,
                                   boolean verified) {

        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Location not found."));

        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLocation(location);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setVerified(verified);

        return activityRepository.save(activity);
    }

    @Transactional
    public void deleteActivity(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));

        List<TravelGroup> travelGroups = travelGroupRepository.findByActivityId(id);

        for (TravelGroup travelGroup : travelGroups) {
            travelGroupMemberRepository.deleteByTravelGroupId(travelGroup.getId());
            travelGroupRepository.delete(travelGroup);
        }

        activityRepository.delete(activity);
    }

}