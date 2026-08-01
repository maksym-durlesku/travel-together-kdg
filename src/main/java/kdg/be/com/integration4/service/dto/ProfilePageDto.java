package kdg.be.com.integration4.service.dto;

import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;

import java.util.List;

public record ProfilePageDto(
        User user,
        List<TravelGroupMember> memberships,
        boolean hasMemberships,
        List<TravelGroup> createdGroups,
        List<Activity> createdActivities
) {}
