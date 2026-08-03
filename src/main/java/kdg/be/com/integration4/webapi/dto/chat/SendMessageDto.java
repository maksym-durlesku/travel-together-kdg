package kdg.be.com.integration4.webapi.dto.chat;

import jakarta.validation.constraints.NotBlank;

public record SendMessageDto(
        @NotBlank(message = "Message content cannot be empty")
        String content
) {}