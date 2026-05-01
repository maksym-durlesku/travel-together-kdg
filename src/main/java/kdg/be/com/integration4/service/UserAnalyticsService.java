package kdg.be.com.integration4.service;

import kdg.be.com.integration4.repository.RouteRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.webapi.dto.analytics.UserAnalyticsDto;
import org.springframework.stereotype.Service;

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
        }

        return new UserAnalyticsDto(createdTrips, joinedTrips, totalSaved);
    }
}