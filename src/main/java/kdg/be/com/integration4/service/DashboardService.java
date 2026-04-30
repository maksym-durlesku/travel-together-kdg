package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.viewmodel.DashboardViewModel;
import kdg.be.com.integration4.controller.viewmodel.FriendActivityViewModel;
import kdg.be.com.integration4.controller.viewmodel.SuggestedTravelFriendViewModel;
import kdg.be.com.integration4.controller.viewmodel.UpcomingActivityViewModel;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.Friend;
import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.ActivityRepository;
import kdg.be.com.integration4.repository.FriendRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

        System.out.println("========== DASHBOARD DEBUG ==========");
        System.out.println("Current user id: " + currentUser.getId());
        System.out.println("Current user email: " + currentUser.getEmail());
        System.out.println("Current server time: " + now);

        List<TravelGroupMember> allMemberships =
                travelGroupMemberRepository.findAllByUserIdWithTravelGroup(currentUser.getId());

        System.out.println("All memberships for current user: " + allMemberships.size());

        for (TravelGroupMember membership : allMemberships) {
            TravelGroup group = membership.getTravelGroup();
            System.out.println("Group id: " + group.getId());

            if (group.getActivity() == null) {
                System.out.println("Activity: NULL");
            } else {
                System.out.println("Activity id: " + group.getActivity().getId());
                System.out.println("Activity title: " + group.getActivity().getTitle());
                System.out.println("Activity start: " + group.getActivity().getStartTime());
            }
        }

        List<TravelGroupMember> currentUserUpcomingMemberships =
                travelGroupMemberRepository.findUpcomingByUserId(currentUser.getId(), now);

        List<Activity> currentUserCreatedUpcomingActivities =
                activityRepository.findUpcomingCreatedByUserId(currentUser.getId(), now);

        System.out.println("Upcoming memberships found: " + currentUserUpcomingMemberships.size());
        System.out.println("Upcoming created activities found: " + currentUserCreatedUpcomingActivities.size());
        System.out.println("=====================================");

        List<Friend> acceptedFriendRelationships = friendRepository.findFriends(currentUser);

        List<User> acceptedFriends = acceptedFriendRelationships.stream()
                .map(friend -> getOtherUser(friend, currentUser))
                .toList();

        List<Long> acceptedFriendIds = acceptedFriends.stream()
                .map(User::getId)
                .toList();

        List<TravelGroupMember> friendUpcomingMemberships = acceptedFriendIds.isEmpty()
                ? List.of()
                : travelGroupMemberRepository.findUpcomingByUserIds(acceptedFriendIds, now);

        List<TravelGroupMember> otherUsersUpcomingMemberships =
                travelGroupMemberRepository.findUpcomingForOtherUsers(currentUser.getId(), now);

        List<UpcomingActivityViewModel> upcomingActivities =
                buildUpcomingActivities(
                        currentUserUpcomingMemberships,
                        currentUserCreatedUpcomingActivities
                );

        List<SuggestedTravelFriendViewModel> suggestedTravelFriends =
                buildSuggestedTravelFriends(
                        currentUser,
                        currentUserUpcomingMemberships,
                        otherUsersUpcomingMemberships,
                        acceptedFriendIds
                );

        List<FriendActivityViewModel> friendActivities =
                buildFriendActivities(friendUpcomingMemberships);

        return new DashboardViewModel(
                getFullName(currentUser),
                upcomingActivities,
                suggestedTravelFriends,
                friendActivities
        );
    }

    private List<UpcomingActivityViewModel> buildUpcomingActivities(List<TravelGroupMember> joinedMemberships,
                                                                    List<Activity> createdActivities) {
        Map<Long, UpcomingActivityViewModel> activitiesById = new LinkedHashMap<>();

        joinedMemberships.stream()
                .sorted(Comparator.comparing(member -> member.getTravelGroup().getActivity().getStartTime()))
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
                .sorted(Comparator.comparing(Activity::getStartTime))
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
                .sorted(Comparator.comparing(UpcomingActivityViewModel::startTime))
                .limit(MAX_UPCOMING_ACTIVITIES)
                .toList();
    }

    private List<SuggestedTravelFriendViewModel> buildSuggestedTravelFriends(User currentUser,
                                                                             List<TravelGroupMember> currentUserMemberships,
                                                                             List<TravelGroupMember> otherUserMemberships,
                                                                             List<Long> acceptedFriendIds) {
        Map<Long, SuggestedCandidate> bestCandidateByUserId = new HashMap<>();
        HashSet<Long> friendIdSet = new HashSet<>(acceptedFriendIds);

        for (TravelGroupMember otherMembership : otherUserMemberships) {
            User otherUser = otherMembership.getUser();

            if (otherUser == null || otherUser.getId() == null) {
                continue;
            }

            if (otherUser.getId().equals(currentUser.getId())) {
                continue;
            }

            if (friendIdSet.contains(otherUser.getId())) {
                continue;
            }

            SuggestedCandidate bestForThisMembership =
                    calculateBestCandidateForMembership(currentUserMemberships, otherMembership);

            if (bestForThisMembership == null || bestForThisMembership.matchScore() <= 0) {
                continue;
            }

            SuggestedCandidate existing = bestCandidateByUserId.get(otherUser.getId());

            if (existing == null || bestForThisMembership.matchScore() > existing.matchScore()) {
                bestCandidateByUserId.put(otherUser.getId(), bestForThisMembership);
            }
        }

        return bestCandidateByUserId.values()
                .stream()
                .sorted(Comparator.comparingInt(SuggestedCandidate::matchScore).reversed())
                .limit(MAX_SUGGESTED_FRIENDS)
                .map(candidate -> {
                    TravelGroupMember member = candidate.otherMembership();
                    User suggestedUser = member.getUser();
                    TravelGroup travelGroup = member.getTravelGroup();
                    Activity activity = travelGroup.getActivity();

                    return new SuggestedTravelFriendViewModel(
                            suggestedUser.getId(),
                            getFullName(suggestedUser),
                            suggestedUser.getEmail(),
                            activity.getId(),
                            activity.getTitle(),
                            travelGroup.getId(),
                            formatTransportType(travelGroup),
                            candidate.matchScore(),
                            candidate.reason()
                    );
                })
                .toList();
    }

    private SuggestedCandidate calculateBestCandidateForMembership(List<TravelGroupMember> currentUserMemberships,
                                                                   TravelGroupMember otherMembership) {
        SuggestedCandidate bestCandidate = null;

        for (TravelGroupMember currentMembership : currentUserMemberships) {
            SuggestedCandidate candidate = calculateCandidate(currentMembership, otherMembership);

            if (candidate.matchScore() <= 0) {
                continue;
            }

            if (bestCandidate == null || candidate.matchScore() > bestCandidate.matchScore()) {
                bestCandidate = candidate;
            }
        }

        return bestCandidate;
    }

    private SuggestedCandidate calculateCandidate(TravelGroupMember currentMembership,
                                                  TravelGroupMember otherMembership) {
        TravelGroup currentTravelGroup = currentMembership.getTravelGroup();
        TravelGroup otherTravelGroup = otherMembership.getTravelGroup();

        Activity currentActivity = currentTravelGroup.getActivity();
        Activity otherActivity = otherTravelGroup.getActivity();

        int score = 0;
        StringBuilder reason = new StringBuilder();

        if (currentActivity.getId().equals(otherActivity.getId())) {
            score += 50;
            reason.append("same activity");
        }

        if (currentTravelGroup.getTransportType() != null
                && currentTravelGroup.getTransportType().equals(otherTravelGroup.getTransportType())) {
            score += 25;
            appendReason(reason, "same transport choice");
        }

        if (currentActivity.getStartTime() != null && otherActivity.getStartTime() != null) {
            long hoursDifference = Math.abs(Duration.between(
                    currentActivity.getStartTime(),
                    otherActivity.getStartTime()
            ).toHours());

            if (hoursDifference <= 2) {
                score += 15;
                appendReason(reason, "similar timing");
            } else if (hoursDifference <= 24) {
                score += 5;
                appendReason(reason, "same day timing");
            }
        }

        Route currentRoute = getBestRoute(currentMembership);
        Route otherRoute = getBestRoute(otherMembership);

        Double distanceBetweenStartPoints = calculateDistanceBetweenStartPoints(currentRoute, otherRoute);

        if (distanceBetweenStartPoints != null) {
            if (distanceBetweenStartPoints <= 2) {
                score += 20;
                appendReason(reason, "nearby starting point");
            } else if (distanceBetweenStartPoints <= 10) {
                score += 10;
                appendReason(reason, "similar route area");
            }
        }

        if (reason.isEmpty()) {
            reason.append("similar travel plans");
        }

        return new SuggestedCandidate(otherMembership, score, reason.toString());
    }

    private List<FriendActivityViewModel> buildFriendActivities(List<TravelGroupMember> memberships) {
        return memberships.stream()
                .map(member -> {
                    User friend = member.getUser();
                    TravelGroup travelGroup = member.getTravelGroup();
                    Activity activity = travelGroup.getActivity();

                    return new FriendActivityViewModel(
                            friend.getId(),
                            getFullName(friend),
                            activity.getId(),
                            activity.getTitle(),
                            travelGroup.getId(),
                            formatTransportType(travelGroup),
                            activity.getStartTime(),
                            getActivityLocation(activity)
                    );
                })
                .limit(MAX_FRIEND_ACTIVITIES)
                .toList();
    }

    private User getOtherUser(Friend friend, User currentUser) {
        if (friend.getSender().getId().equals(currentUser.getId())) {
            return friend.getReceiver();
        }

        return friend.getSender();
    }

    private String getFullName(User user) {
        String firstName = user.getFirstName() == null ? "" : user.getFirstName();
        String lastName = user.getLastName() == null ? "" : user.getLastName();

        String fullName = (firstName + " " + lastName).trim();

        if (fullName.isBlank()) {
            return user.getEmail() == null ? "Unknown user" : user.getEmail();
        }

        return fullName;
    }

    private String getActivityLocation(Activity activity) {
        if (activity.getLocationLabel() != null && !activity.getLocationLabel().isBlank()) {
            return activity.getLocationLabel();
        }

        return "No location";
    }

    private String formatTransportType(TravelGroup travelGroup) {
        if (travelGroup.getTransportType() == null) {
            return "Unknown";
        }

        return travelGroup.getTransportType()
                .name()
                .replace("_", " ")
                .toLowerCase();
    }

    private Route getBestRoute(TravelGroupMember member) {
        if (member.getRoute() != null) {
            return member.getRoute();
        }

        if (member.getTravelGroup() != null) {
            return member.getTravelGroup().getRoute();
        }

        return null;
    }

    private Double calculateDistanceBetweenStartPoints(Route firstRoute, Route secondRoute) {
        if (firstRoute == null || secondRoute == null) {
            return null;
        }

        if (firstRoute.getFromLat() == null || firstRoute.getFromLon() == null
                || secondRoute.getFromLat() == null || secondRoute.getFromLon() == null) {
            return null;
        }

        return haversineDistanceKm(
                firstRoute.getFromLat(),
                firstRoute.getFromLon(),
                secondRoute.getFromLat(),
                secondRoute.getFromLon()
        );
    }

    private double haversineDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int earthRadiusKm = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return earthRadiusKm * c;
    }

    private void appendReason(StringBuilder reason, String newReason) {
        if (!reason.isEmpty()) {
            reason.append(", ");
        }

        reason.append(newReason);
    }

    private record SuggestedCandidate(
            TravelGroupMember otherMembership,
            int matchScore,
            String reason
    ) {
    }
}