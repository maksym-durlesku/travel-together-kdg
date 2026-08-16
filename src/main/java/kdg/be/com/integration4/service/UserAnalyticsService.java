package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.webapi.dto.analytics.UserAnalyticsDto;
import kdg.be.com.integration4.webapi.dto.analytics.UserCo2ChartDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserAnalyticsService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public UserAnalyticsService(TravelGroupRepository travelGroupRepository,
                                TravelGroupMemberRepository travelGroupMemberRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
    }

    public UserAnalyticsDto getUserAnalytics(Long userId) {

        List<TravelGroup> createdGroups = travelGroupRepository.findAllByCreatorIdWithParticipants(userId);

        int createdTrips = createdGroups.size();

        List<TravelGroupMember> memberships = travelGroupMemberRepository.findAllByUserIdForAnalytics(userId);

        int joinedTrips = memberships.size();

        double totalSaved = 0.0;

        List<UserCo2ChartDto> co2Chart = new ArrayList<>();


        for (TravelGroupMember member : memberships) {
            TravelGroup group = member.getTravelGroup();
            if (group == null || group.getRoute() == null) {
                continue;
            }

            Route route = group.getRoute();
            double total = route.getSavedEmissionKg() != null ? route.getSavedEmissionKg() : 0.0;
            int participants = group.getParticipants() != null ? group.getParticipants().size() : 0;


            double perUser = participants > 0 ? total / participants : 0.0;

            totalSaved += perUser;

            String groupName = "Travel Group #" + group.getId();
            if (group.getActivity() != null && group.getActivity().getTitle() != null) {
                groupName = group.getActivity().getTitle();
            }


            co2Chart.add(
                    new UserCo2ChartDto(
                            groupName,
                            perUser
                    )
            );
        }


        return new UserAnalyticsDto(
                createdTrips,
                joinedTrips,
                totalSaved,
                co2Chart
        );
    }
}