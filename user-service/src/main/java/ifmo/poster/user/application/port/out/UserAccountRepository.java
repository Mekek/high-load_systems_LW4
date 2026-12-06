package ifmo.poster.user.application.port.out;

import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.user.domain.UserAccount;
import java.util.Optional;

public interface UserAccountRepository {

    Optional<UserAccount> findById(Long id);

    Optional<UserAccount> findByUserName(String userName);

    Optional<UserAccount> findByEmail(String email);

    UserAccount save(UserAccount account);

    void deleteById(Long id);

    PageResult<UserAccount> findAll(int page, int size);

    void clearDemoData();
}
