package kdg.be.com.integration4.webapi.dto.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SuggestedLocationDto {
    @NotBlank(message = "This field is required")
    private String label;

    @NotNull(message = "Please select a location from suggestions")
    private Double latitude;

    @NotNull(message = "Please select a location from suggestions")
    private Double longitude;
}
