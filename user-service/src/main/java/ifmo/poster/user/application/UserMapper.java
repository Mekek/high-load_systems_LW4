package ifmo.poster.user.application;

import ifmo.poster.contracts.user.UserDto;
import ifmo.poster.user.domain.UserAccount;

public final class UserMapper {

    private UserMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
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
