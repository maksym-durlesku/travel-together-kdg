package kdg.be.com.integration4.controller.viewmodel;

import kdg.be.com.integration4.domain.Activity;

public record ActivityViewModel(Activity activity, boolean canDelete) {
}

