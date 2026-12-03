package ifmo.poster.user.domain;

import ifmo.poster.contracts.enums.Role;

public record UserAccount(
        Long id,
        String userName,
        String email,
        String passwordHash,
        Role role,
        boolean enabled,
        boolean locked,
        long tokenVersion
) {

    public UserAccount withProfile(String userName, String email, Role role) {
        return new UserAccount(id, userName, email, passwordHash, role, enabled, locked, tokenVersion);
    }

    public UserAccount withStatus(boolean enabled, boolean locked) {
        return new UserAccount(id, userName, email, passwordHash, role, enabled, locked, tokenVersion);
    }

    public UserAccount withPassword(String passwordHash) {
        return new UserAccount(id, userName, email, passwordHash, role, enabled, locked, tokenVersion);
    }

    public UserAccount incrementTokenVersion() {
        return new UserAccount(id, userName, email, passwordHash, role, enabled, locked, tokenVersion + 1);
    }

    public boolean active() {
        return enabled && !locked;
    }
}
