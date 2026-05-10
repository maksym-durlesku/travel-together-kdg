package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;

import java.time.LocalDateTime;

public record TravelGroupDto(
        Long id,
        TransportType transportType,
        LocalDateTime createdAt,
        Long activityId,
        String activityTitle,
        String locationLabel,
        LocalDateTime activityStartTime
) {
    public static TravelGroupDto fromTravelGroup(TravelGroup travelGroup) {
        return new TravelGroupDto(
                travelGroup.getId(),
                travelGroup.getTransportType(),
                travelGroup.getCreatedAt(),

                travelGroup.getActivity() != null ? travelGroup.getActivity().getId() : null,
                travelGroup.getActivity() != null ? travelGroup.getActivity().getTitle() : null,
                travelGroup.getActivity() != null ? travelGroup.getActivity().getLocationLabel() : null,
                travelGroup.getActivity() != null ? travelGroup.getActivity().getStartTime() : null
        );
    }
}