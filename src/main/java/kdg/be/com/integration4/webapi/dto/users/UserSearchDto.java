package kdg.be.com.integration4.webapi.dto.users;

public record UserSearchDto(
        Long id,
        String fullName,
        String email,
        String status
) {}