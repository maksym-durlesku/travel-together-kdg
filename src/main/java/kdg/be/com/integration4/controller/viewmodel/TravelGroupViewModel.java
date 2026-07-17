package kdg.be.com.integration4.controller.viewmodel;

import kdg.be.com.integration4.domain.TravelGroup;

public record TravelGroupViewModel(TravelGroup group, boolean canModify) {
}
