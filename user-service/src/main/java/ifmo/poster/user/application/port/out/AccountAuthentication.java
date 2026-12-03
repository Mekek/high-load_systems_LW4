package ifmo.poster.user.application.port.out;

import ifmo.poster.user.domain.UserAccount;

public interface AccountAuthentication {

    UserAccount authenticate(String userName, String password);

    UserAccount loadByUsername(String userName);
}
