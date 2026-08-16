package kdg.be.com.integration4.webapi.dto.activity;

import kdg.be.com.integration4.domain.Activity;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface ActivityMapper {
    ActivityDto toActivityDto(Activity activity);
}