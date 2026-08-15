package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.viewmodel.DashboardViewModel;
import kdg.be.com.integration4.controller.viewmodel.FriendActivityViewModel;
import kdg.be.com.integration4.controller.viewmodel.SuggestedTravelFriendViewModel;
import kdg.be.com.integration4.controller.viewmodel.UpcomingActivityViewModel;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.Friend;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.RelationshipStatus;
import kdg.be.com.integration4.repository.ActivityRepository;
import kdg.be.com.integration4.repository.FriendRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.util.UserUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static kdg.be.com.integration4.util.UserUtils.getFullName;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final int MAX_UPCOMING_ACTIVITIES = 5;
    private static final int MAX_SUGGESTED_FRIENDS = 5;
    private static final int MAX_FRIEND_ACTIVITIES = 5;

    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final FriendRepository friendRepository;
    private final ActivityRepository activityRepository;

    public DashboardService(TravelGroupMemberRepository travelGroupMemberRepository,
                            FriendRepository friendRepository,
                            ActivityRepository activityRepository) {
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.friendRepository = friendRepository;
        this.activityRepository = activityRepository;
    }

    public DashboardViewModel getDashboardForUser(User currentUser) {
        LocalDateTime now = LocalDateTime.now();

        List<TravelGroupMember> currentUserUpcomingMemberships = travelGroupMemberRepository.findUpcomingByUserId(currentUser.getId(), now);
        List<Activity> currentUserCreatedUpcomingActivities = activityRepository.findUpcomingCreatedByUserId(currentUser.getId(), now);
        List<Friend> acceptedFriendRelationships = friendRepository.findFriends(currentUser, RelationshipStatus.ACCEPTED);
        List<User> acceptedFriends = acceptedFriendRelationships.stream()
                .map(friend -> getOtherUser(friend, currentUser))
                .toList();
        List<Long> acceptedFriendIds = acceptedFriends.stream()
                .map(User::getId)
                .toList();
        List<TravelGroupMember> friendUpcomingMemberships = acceptedFriendIds.isEmpty()
                ? List.of()
                : travelGroupMemberRepository.findUpcomingByUserIds(acceptedFriendIds, now);
        List<Activity> friendCreatedUpcomingActivities = acceptedFriendIds.isEmpty()
                ? List.of()
                : activityRepository.findUpcomingCreatedByUserIds(acceptedFriendIds, now);
        List<TravelGroupMember> sameGroupMembers =
                travelGroupMemberRepository.findMembersFromGroupsJoinedByUser(currentUser.getId());
        List<UpcomingActivityViewModel> upcomingActivities = buildUpcomingActivities(
                        currentUserUpcomingMemberships,
                        currentUserCreatedUpcomingActivities
                );
        List<SuggestedTravelFriendViewModel> suggestedTravelFriends = buildSuggestedTravelFriendsFromJoinedGroups(
                        currentUser,
                        sameGroupMembers
                );
        List<FriendActivityViewModel> friendActivities = buildFriendActivities(
                        currentUser,
                        friendUpcomingMemberships,
                        friendCreatedUpcomingActivities
                );
        return new DashboardViewModel(
                getFullName(currentUser),
                upcomingActivities,
                suggestedTravelFriends,
                friendActivities
        );
    }

    private List<UpcomingActivityViewModel> buildUpcomingActivities(List<TravelGroupMember> joinedMemberships,
                                                                    List<Activity> createdActivities) {
        Map<Long, UpcomingActivityViewModel> activitiesById = new HashMap<>();

        joinedMemberships.stream()
                .filter(member -> member.getTravelGroup() != null)
                .filter(member -> member.getTravelGroup().getActivity() != null)
                .sorted(Comparator.comparing(member -> safeDate(member.getTravelGroup().getActivity().getStartTime())))
                .forEach(member -> {
                    TravelGroup travelGroup = member.getTravelGroup();
                    Activity activity = travelGroup.getActivity();

                    activitiesById.put(
                            activity.getId(),
                            new UpcomingActivityViewModel(
                                    activity.getId(),
                                    travelGroup.getId(),
                                    activity.getTitle(),
                                    getActivityLocation(activity),
                                    activity.getStartTime(),
                                    formatTransportType(travelGroup)
                            )
                    );
                });

        createdActivities.stream()
                .filter(activity -> activity.getId() != null)
                .sorted(Comparator.comparing(activity -> safeDate(activity.getStartTime())))
                .forEach(activity -> activitiesById.putIfAbsent(
                        activity.getId(),
                        new UpcomingActivityViewModel(
                                activity.getId(),
                                null,
                                activity.getTitle(),
                                getActivityLocation(activity),
                                activity.getStartTime(),
                                "created activity"
                        )
                ));

        return activitiesById.values()
                .stream()
                .sorted(Comparator.comparing(activity -> safeDate(activity.startTime())))
                .limit(MAX_UPCOMING_ACTIVITIES)
                .toList();
    }

    private List<SuggestedTravelFriendViewModel> buildSuggestedTravelFriendsFromJoinedGroups(
            User currentUser,
            List<TravelGroupMember> sameGroupMembers
    ) {
        List<Long> candidateIds = sameGroupMembers.stream()
                .map(TravelGroupMember::getUser)
                .filter(u -> u != null && u.getId() != null)
                .map(User::getId)
                .filter(id -> !id.equals(currentUser.getId()))
                .distinct()
                .toList();

        Set<Long> existingRelationshipUserIds = candidateIds.isEmpty()
                ? Set.of()
                : friendRepository.findBetweenUserAndCandidates(currentUser, candidateIds).stream()
                .map(f -> f.getSender().getId().equals(currentUser.getId())
                        ? f.getReceiver().getId()
                        : f.getSender().getId())
                .collect(Collectors.toSet());

        Map<Long, SuggestedTravelFriendViewModel> suggestionsByUserId = new LinkedHashMap<>();

        for (TravelGroupMember member : sameGroupMembers) {
            User suggestedUser = member.getUser();

            if (suggestedUser == null || suggestedUser.getId() == null) {
                continue;
            }

            if (suggestedUser.getId().equals(currentUser.getId())) {
                continue;
            }

            if (existingRelationshipUserIds.contains(suggestedUser.getId())) {
                continue;
            }

            TravelGroup travelGroup = member.getTravelGroup();

            if (travelGroup == null) {
                continue;
            }

            Activity activity = travelGroup.getActivity();

            Long activityId = activity == null ? null : activity.getId();
            String activityTitle = activity == null ? "Travel group" : activity.getTitle();

            suggestionsByUserId.putIfAbsent(
                    suggestedUser.getId(),
                    new SuggestedTravelFriendViewModel(
                            suggestedUser.getId(),
                            getFullName(suggestedUser),
                            suggestedUser.getEmail(),
                            activityId,
                            activityTitle,
                            travelGroup.getId(),
                            formatTransportType(travelGroup),
                            100,
                            "same travel group"
                    )
            );
        }

        return suggestionsByUserId.values()
                .stream()
                .limit(MAX_SUGGESTED_FRIENDS)
                .toList();
    }

    private List<FriendActivityViewModel> buildFriendActivities(
            User currentUser,
            List<TravelGroupMember> memberships,
            List<Activity> createdActivities) {
        List<Long> groupIds = memberships.stream()
                .filter(m -> m.getTravelGroup() != null)
                .map(m -> m.getTravelGroup().getId())
                .distinct()
                .toList();

        Set<Long> currentUserGroupIds = groupIds.isEmpty() ? Set.of() : new HashSet<>(travelGroupMemberRepository.findGroupIdsUserIsMemberOf(currentUser.getId(), groupIds));

        Map<String, FriendActivityViewModel> activitiesByKey = new HashMap<>();

        memberships.stream()
                .filter(member -> member.getUser() != null)
                .filter(member -> member.getTravelGroup() != null)
                .filter(member -> member.getTravelGroup().getActivity() != null)
                .sorted(Comparator.comparing(
                        member -> safeDate(
                                member.getTravelGroup()
                                        .getActivity()
                                        .getStartTime()
                        )
                ))
                .forEach(member -> {

                    User friend = member.getUser();
                    TravelGroup travelGroup = member.getTravelGroup();
                    Activity activity = travelGroup.getActivity();

                    String key = friend.getId() + "-" + activity.getId();

                    activitiesByKey.putIfAbsent(
                            key,
                            new FriendActivityViewModel(
                                    friend.getId(),
                                    getFullName(friend),
                                    activity.getId(),
                                    activity.getTitle(),
                                    travelGroup.getId(),
                                    formatTransportType(travelGroup),
                                    activity.getStartTime(),
                                    getActivityLocation(activity),
                                    currentUserGroupIds.contains(travelGroup.getId())
                            )
                    );
                });

        createdActivities.stream()
                .filter(activity -> activity.getCreator() != null)
                .filter(activity -> activity.getCreator().getId() != null)
                .sorted(Comparator.comparing(
                        activity -> safeDate(activity.getStartTime())
                ))
                .forEach(activity -> {

                    User friend = activity.getCreator();

                    String key =
                            friend.getId() + "-" + activity.getId();

                    activitiesByKey.putIfAbsent(
                            key,
                            new FriendActivityViewModel(
                                    friend.getId(),
                                    getFullName(friend),
                                    activity.getId(),
                                    activity.getTitle(),
                                    null,
                                    "created activity",
                                    activity.getStartTime(),
                                    getActivityLocation(activity),
                                    false
                            )
                    );
                });

        return activitiesByKey.values()
                .stream()
                .sorted(Comparator.comparing(
                        activity -> safeDate(activity.startTime())
                ))
                .limit(MAX_FRIEND_ACTIVITIES)
                .toList();
    }

    private User getOtherUser(Friend friend, User currentUser) {
        if (friend.getSender().getId().equals(currentUser.getId())) {
            return friend.getReceiver();
        }

        return friend.getSender();
    }


    private String getActivityLocation(Activity activity) {
        if (activity.getLocationLabel() != null && !activity.getLocationLabel().isBlank()) {
            return activity.getLocationLabel();
        }

        return "No location";
    }

    private String formatTransportType(TravelGroup travelGroup) {
        if (travelGroup == null || travelGroup.getTransportType() == null) {
            return "Unknown";
        }

        return travelGroup.getTransportType()
                .name()
                .replace("_", " ")
                .toLowerCase();
    }

    private LocalDateTime safeDate(LocalDateTime dateTime) {
        return dateTime == null ? LocalDateTime.MAX : dateTime;
    }
}