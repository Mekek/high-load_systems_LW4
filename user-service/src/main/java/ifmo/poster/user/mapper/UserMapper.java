package ifmo.poster.user.mapper;

import ifmo.poster.contracts.user.UserDto;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.user.dto.UserResponse;

public final class UserMapper {

    private UserMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    public static UserResponse toResponse(UserAccount account) {
        return new UserResponse(
                account.id(),
                account.userName(),
                account.email(),
                account.role(),
                account.enabled(),
                account.locked()
        );
    }

    public static UserDto toContract(UserAccount account) {
        return new UserDto(
                account.id(),
                account.userName(),
                account.email(),
                account.role(),
                account.enabled(),
                account.locked(),
                account.tokenVersion()
        );
    }

    public static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim();
    }
}
