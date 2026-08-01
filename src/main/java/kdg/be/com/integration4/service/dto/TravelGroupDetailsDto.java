package kdg.be.com.integration4.service.dto;

import kdg.be.com.integration4.domain.*;

import java.util.List;

public record TravelGroupDetailsDto(
        TravelGroup travelGroup,
        List<TravelGroupMember> members,
        boolean canModify,
        boolean isMember,
        List<Activity> activities,
        List<TravelGroupMessage> messages
) {}
