package kdg.be.com.integration4.controller.mapper;

import kdg.be.com.integration4.controller.viewmodel.ActivityDetailsViewModel;
import kdg.be.com.integration4.domain.Activity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class ActivityDetailsMapper {

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter INPUT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public ActivityDetailsViewModel toViewModel(Activity activity) {
        ActivityDetailsViewModel vm = new ActivityDetailsViewModel();

        vm.setId(activity.getId());
        vm.setTitle(activity.getTitle());
        vm.setDescription(activity.getDescription());
        vm.setVerified(activity.isVerified());
        vm.setLocationDisplay(mapLocationDisplay(activity));
        vm.setCreatorDisplay(mapCreatorDisplay(activity));
        vm.setCreatorId(mapCreatorId(activity));
        vm.setStartTimeDisplay(formatForDisplay(activity.getStartTime()));
        vm.setEndTimeDisplay(formatForDisplay(activity.getEndTime()));
        vm.setCreatedAtDisplay(formatForDisplay(activity.getCreatedAt()));
        vm.setStartTimeValue(formatForInput(activity.getStartTime()));
        vm.setEndTimeValue(formatForInput(activity.getEndTime()));
        vm.setLocationLabel(activity.getLocationLabel());
        return vm;
    }

    private String mapLocationDisplay(Activity activity) {
        String label = activity.getLocationLabel();

        if (label != null && !label.isBlank()) {
            return label;
        }
        return "Unknown location";
    }

    private String mapCreatorDisplay(Activity activity) {
        if (activity.getCreator() == null) {
            return "N/A";
        }

        return activity.getCreator().getFirstName() + " " + activity.getCreator().getLastName();
    }

    private Long mapCreatorId(Activity activity) {
        if (activity.getCreator() == null) {
            return null;
        }
        return activity.getCreator().getId();
    }

    private String formatForDisplay(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }

        return dateTime.format(DISPLAY_FORMATTER);
    }

    private String formatForInput(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }

        return dateTime.format(INPUT_FORMATTER);
    }
}