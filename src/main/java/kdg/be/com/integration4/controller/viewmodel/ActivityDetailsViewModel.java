package kdg.be.com.integration4.controller.viewmodel;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ActivityDetailsViewModel {

    private Long id;
    private String title;
    private String description;
    private boolean verified;
    private String locationDisplay;
    private String locationLabel;
    private String creatorDisplay;
    private Long creatorId;
    private String startTimeDisplay;
    private String endTimeDisplay;
    private String createdAtDisplay;
    private String startTimeValue;
    private String endTimeValue;
    private boolean canModify;

}