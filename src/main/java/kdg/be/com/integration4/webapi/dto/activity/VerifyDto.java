package kdg.be.com.integration4.webapi.dto.activity;

import jakarta.validation.constraints.NotNull;

public record VerifyDto(
        @NotNull(message = "Verified flag is required")
        Boolean verified
) {}