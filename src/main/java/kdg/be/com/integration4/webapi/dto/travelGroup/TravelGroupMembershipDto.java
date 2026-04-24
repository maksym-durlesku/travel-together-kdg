package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.webapi.dto.users.MemberDto;

import java.util.List;

public record TravelGroupMembershipDto(
        boolean member,
        int memberCount,
        List<MemberDto> members
) {}