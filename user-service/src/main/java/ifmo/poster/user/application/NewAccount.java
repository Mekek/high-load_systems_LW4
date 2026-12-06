package ifmo.poster.user.application;

import ifmo.poster.contracts.enums.Role;

public record NewAccount(String userName, String email, String password, Role role) {
}
