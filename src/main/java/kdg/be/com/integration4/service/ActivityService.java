package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.ActivityRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.repository.UserRepository;
import kdg.be.com.integration4.webapi.dto.SuggestedLocationDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public ActivityService(ActivityRepository activityRepository,
                           UserRepository userRepository,
                           TravelGroupRepository travelGroupRepository,
                           TravelGroupMemberRepository travelGroupMemberRepository) {
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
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

//        User creator = userRepository.findByOriginalId(originalUserId)
//                .orElseThrow(() -> new IllegalArgumentException("Creator not found."));


        Activity activity = new Activity();
        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLatitude(latitude);
        activity.setLongitude(longitude);
        activity.setLocationLabel(locationLabel);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setVerified(verified);
        activity.setCreatedAt(createdAt);
        //activity.setCreator(creator);

        return activityRepository.save(activity);
    }

    @Transactional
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
        activity.setCreatedAt(LocalDateTime.now());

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