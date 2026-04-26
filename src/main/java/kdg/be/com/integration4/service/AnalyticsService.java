package kdg.be.com.integration4.service;

import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.webapi.dto.analytics.UserAnalyticsDto;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AnalyticsService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public AnalyticsService(TravelGroupRepository travelGroupRepository,
                            TravelGroupMemberRepository travelGroupMemberRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
    }

    public UserAnalyticsDto getUserAnalytics(Long userId) {

        var createdGroups = travelGroupRepository.findAllByCreatorIdWithDetails(userId);
        int createdTrips = createdGroups.size();

        var memberships = travelGroupMemberRepository.findAllByUserIdWithTravelGroup(userId);
        int joinedTrips = memberships.size();

        double totalSaved = 0.0;
        Set<Long> countedRoutes = new HashSet<>();

        for (var group : createdGroups) {
            if (group.getRoute() != null) {
                Long routeId = group.getRoute().getId();

                if (countedRoutes.add(routeId)) {
                    Double saved = group.getRoute().getSavedEmissionKg();
                    totalSaved += (saved != null ? saved : 0.0);
                }
            }
        }

        for (var member : memberships) {
            var route = member.getRoute();

            if (route != null) {
                Long routeId = route.getId();

                if (countedRoutes.add(routeId)) {
                    Double saved = route.getSavedEmissionKg();
                    totalSaved += (saved != null ? saved : 0.0);
                }
            }
        }

        return new UserAnalyticsDto(createdTrips, joinedTrips, totalSaved);
    }
}