package ifmo.poster.user.adapter.out.persistence;

import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.user.application.port.out.UserAccountRepository;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.user.adapter.out.persistence.User;
import ifmo.poster.user.adapter.out.persistence.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class JpaUserAccountAdapter implements UserAccountRepository {

    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<UserAccount> findById(Long id) {
        return userRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<UserAccount> findByUserName(String userName) {
        return userRepository.findByUserName(userName).map(this::toDomain);
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        return userRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public UserAccount save(UserAccount account) {
        User entity = account.id() == null
                ? new User()
                : userRepository.findById(account.id()).orElseGet(User::new);
        entity.setUserName(account.userName());
        entity.setEmail(account.email());
        entity.setPasswordHash(account.passwordHash());
        entity.setRole(account.role());
        entity.setEnabled(account.enabled());
        entity.setLocked(account.locked());
        entity.setTokenVersion(account.tokenVersion());
        return toDomain(userRepository.save(entity));
    }

    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public PageResult<UserAccount> findAll(int page, int size) {
        var found = userRepository.findAll(PageRequest.of(page, size));
        return new PageResult<>(found.getContent().stream().map(this::toDomain).toList(), found.getTotalElements());
    }

    @Override
    @Transactional
    public void clearDemoData() {
        entityManager.createNativeQuery("TRUNCATE TABLE notifications RESTART IDENTITY CASCADE")
                .executeUpdate();
        entityManager.createNativeQuery("TRUNCATE TABLE revoked_refresh_tokens")
                .executeUpdate();
        entityManager.createNativeQuery("DELETE FROM users WHERE username <> 'admin'")
                .executeUpdate();
    }

    private UserAccount toDomain(User user) {
        return new UserAccount(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole(),
                user.isEnabled(),
                user.isLocked(),
                user.getTokenVersion()
        );
    }
}
