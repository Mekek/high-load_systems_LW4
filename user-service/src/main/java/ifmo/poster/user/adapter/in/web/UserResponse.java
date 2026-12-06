package ifmo.poster.user.adapter.in.web;

import ifmo.poster.contracts.enums.Role;

public record UserResponse(
        Long id,
        String userName,
        String email,
        Role role,
        boolean enabled,
        boolean locked
) {
}
