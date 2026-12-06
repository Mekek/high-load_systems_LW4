package ifmo.poster.user.application;

import ifmo.poster.contracts.enums.Role;
import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.contracts.user.UserDto;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.user.application.port.out.PasswordHasher;
import ifmo.poster.user.application.port.out.UserAccountRepository;
import ifmo.poster.user.application.port.out.UserNotificationRepository;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.user.application.AuthenticationFailedException;
import ifmo.poster.user.application.UserMapper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import ifmo.poster.contracts.exception.ForbiddenException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserAccountRepository userAccounts;
    private final UserNotificationRepository notifications;
    private final TransactionTemplate transactionTemplate;
    private final PasswordHasher passwordHasher;

    public Mono<UserAccount> create(NewAccount account) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> createOne(account)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<List<UserAccount>> createBulk(List<NewAccount> accounts) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    assertUniqueWithinBatch(accounts);
                    List<UserAccount> created = new ArrayList<>(accounts.size());
                    for (NewAccount account : accounts) {
                        created.add(createOne(account));
                    }
                    return created;
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> clearAllData() {
        return Mono.<Void>fromRunnable(() -> transactionTemplate.executeWithoutResult(status ->
                        userAccounts.clearDemoData()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserAccount> getById(Long id) {
        return Mono.fromCallable(() -> requireUser(id))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserDto> getContractById(Long id) {
        return Mono.fromCallable(() -> UserMapper.toContract(requireUser(id)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<PageResult<UserAccount>> findAll(int page, int size) {
        return Mono.fromCallable(() -> {
                    Pagination.validate(page, size);
                    return userAccounts.findAll(page, size);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserAccount> update(
            Long id,
            String userName,
            String email,
            Role role,
            AuthenticatedUser actor
    ) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    UserAccount user = requireUser(id);
                    if (!actor.isAdmin() && role != user.role()) {
                        throw new ForbiddenException("Пользователь не может менять собственную роль");
                    }
                    assertUnique(userName, email, id);
                    UserAccount updated = user.withProfile(userName, UserMapper.normalizeEmail(email), role);
                    if (!user.userName().equals(updated.userName()) || user.role() != updated.role()) {
                        updated = updated.incrementTokenVersion();
                    }
                    return userAccounts.save(updated);
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserAccount> updateStatus(Long id, boolean enabled, boolean locked) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    UserAccount user = requireUser(id);
                    UserAccount updated = user;
                    if (user.enabled() != enabled || user.locked() != locked) {
                        updated = user.withStatus(enabled, locked).incrementTokenVersion();
                    }
                    return userAccounts.save(updated);
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> changePassword(Long id, String currentPassword, String newPassword) {
        return Mono.<Void>fromRunnable(() -> transactionTemplate.executeWithoutResult(status -> {
                    UserAccount user = requireUser(id);
                    if (!passwordHasher.matches(currentPassword, user.passwordHash())) {
                        throw new AuthenticationFailedException("Неверный текущий пароль");
                    }
                    userAccounts.save(user.withPassword(passwordHasher.hash(newPassword)).incrementTokenVersion());
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> delete(Long id) {
        return Mono.<Void>fromRunnable(() -> transactionTemplate.executeWithoutResult(status -> {
                    requireUser(id);
                    notifications.deleteByUserId(id);
                    userAccounts.deleteById(id);
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private UserAccount createOne(NewAccount account) {
        assertUnique(account.userName(), account.email(), null);
        return userAccounts.save(new UserAccount(
                null,
                account.userName(),
                UserMapper.normalizeEmail(account.email()),
                passwordHasher.hash(account.password()),
                account.role(),
                true,
                false,
                0L
        ));
    }

    private UserAccount requireUser(Long id) {
        return userAccounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: id=" + id));
    }

    private void assertUniqueWithinBatch(List<NewAccount> accounts) {
        Set<String> names = new HashSet<>();
        Set<String> emails = new HashSet<>();
        for (NewAccount account : accounts) {
            String userName = account.userName().trim().toLowerCase(Locale.ROOT);
            if (!names.add(userName)) {
                throw new ConflictException("Дубликат имени пользователя в запросе: " + account.userName());
            }
            if (account.email() == null || account.email().isBlank()) {
                continue;
            }
            String email = account.email().trim().toLowerCase(Locale.ROOT);
            if (!emails.add(email)) {
                throw new ConflictException("Дубликат email в запросе: " + account.email());
            }
        }
    }

    private void assertUnique(String userName, String email, Long currentUserId) {
        userAccounts.findByUserName(userName)
                .filter(existing -> currentUserId == null || !existing.id().equals(currentUserId))
                .ifPresent(existing -> {
                    throw new ConflictException("Имя пользователя уже занято: " + userName);
                });

        if (email == null || email.isBlank()) {
            return;
        }

        userAccounts.findByEmail(email.trim())
                .filter(existing -> currentUserId == null || !existing.id().equals(currentUserId))
                .ifPresent(existing -> {
                    throw new ConflictException("Email уже занят: " + email);
                });
    }
}
