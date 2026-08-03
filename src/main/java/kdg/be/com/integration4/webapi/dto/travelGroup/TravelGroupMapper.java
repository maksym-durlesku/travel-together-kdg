package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.domain.TravelGroup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface TravelGroupMapper {

    @Mapping(source = "activity.id", target = "activityId")
    @Mapping(source = "activity.title", target = "activityTitle")
    @Mapping(source = "activity.locationLabel", target = "locationLabel")
    @Mapping(source = "activity.startTime", target = "activityStartTime")
    TravelGroupDto toTravelGroupDto(TravelGroup group);
}