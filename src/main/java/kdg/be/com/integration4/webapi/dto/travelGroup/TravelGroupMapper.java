package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.domain.TravelGroup;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface TravelGroupMapper {
    TravelGroupDto toTravelGroupDto(TravelGroup group);
}