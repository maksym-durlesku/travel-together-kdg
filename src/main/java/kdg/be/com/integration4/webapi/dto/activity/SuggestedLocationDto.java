package kdg.be.com.integration4.webapi.dto.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

public record SuggestedLocationDto(

        @NotBlank(message = "This field is required")
        String label,

        @NotNull(message = "Please select a location from suggestions")
        Double latitude,

        @NotNull(message = "Please select a location from suggestions")
        Double longitude

) {}