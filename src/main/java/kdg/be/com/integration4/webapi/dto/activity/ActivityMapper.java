package kdg.be.com.integration4.webapi.dto.activity;

import kdg.be.com.integration4.domain.Activity;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Component
public class ActivityMapper {

    public ActivityDto toActivityDto(Activity activity) {

        return new ActivityDto(
                activity.getId(),
                activity.getTitle(),
                activity.getDescription(),
                activity.getStartTime(),
                activity.getEndTime(),
                activity.isVerified(),
                activity.getLatitude(),
                activity.getLongitude(),
                activity.getLocationLabel()
        );
    }
}