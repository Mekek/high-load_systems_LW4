package ifmo.poster.user.application.port.out;

import ifmo.poster.user.domain.UserAccount;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserAccountRepository {

    Optional<UserAccount> findById(Long id);

    Optional<UserAccount> findByUserName(String userName);

    Optional<UserAccount> findByEmail(String email);

    UserAccount save(UserAccount account);

    void deleteById(Long id);

    Page<UserAccount> findAll(Pageable pageable);

    void clearDemoData();
}
