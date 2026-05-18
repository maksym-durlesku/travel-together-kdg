package kdg.be.com.integration4.service;

import kdg.be.com.integration4.repository.RouteRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.webapi.dto.analytics.UserAnalyticsDto;
import kdg.be.com.integration4.webapi.dto.analytics.UserCo2ChartDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserAnalyticsService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final RouteRepository routeRepository;

    public UserAnalyticsService(TravelGroupRepository travelGroupRepository,
                                TravelGroupMemberRepository travelGroupMemberRepository,
                                RouteRepository routeRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.routeRepository = routeRepository;
    }

    public UserAnalyticsDto getUserAnalytics(Long userId) {

        var createdGroups = travelGroupRepository.findAllByCreatorIdWithParticipants(userId);
        int createdTrips = createdGroups.size();

        var memberships = travelGroupMemberRepository.findAllByUserIdWithTravelGroup(userId);
        int joinedTrips = memberships.size();

        double totalSaved = 0.0;
        List<UserCo2ChartDto> co2Chart = new ArrayList<>();

        for (var member : memberships) {

            var group = member.getTravelGroup();

            if (group == null || group.getRoute() == null) continue;

            var freshRoute = routeRepository.findById(group.getRoute().getId())
                    .orElse(null);

            if (freshRoute == null) continue;

            double total = freshRoute.getSavedEmissionKg() != null
                    ? freshRoute.getSavedEmissionKg()
                    : 0.0;

            int participants = travelGroupMemberRepository
                    .countByTravelGroupId(group.getId());

            double perUser = participants > 0 ? total / participants : 0.0;

            totalSaved += perUser;

            String groupName = "Travel Group #" + group.getId();

            if (group.getActivity() != null && group.getActivity().getTitle() != null) {
                groupName = group.getActivity().getTitle();
            }

            co2Chart.add(new UserCo2ChartDto(groupName, perUser));
        }

        return new UserAnalyticsDto(
                createdTrips,
                joinedTrips,
                totalSaved,
                co2Chart
        );
    }
}