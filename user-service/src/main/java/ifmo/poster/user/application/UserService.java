package ifmo.poster.user.application;

import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.contracts.user.UserDto;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.user.application.port.out.PasswordHasher;
import ifmo.poster.user.application.port.out.UserAccountRepository;
import ifmo.poster.user.application.port.out.UserNotificationRepository;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.user.dto.ChangePasswordRequest;
import ifmo.poster.user.dto.CreateUserRequest;
import ifmo.poster.user.dto.UpdateUserRequest;
import ifmo.poster.user.dto.UpdateUserStatusRequest;
import ifmo.poster.user.dto.UserResponse;
import ifmo.poster.user.exception.AuthenticationFailedException;
import ifmo.poster.user.mapper.UserMapper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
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

    public Mono<UserResponse> create(CreateUserRequest request) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> createOne(request)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<List<UserResponse>> createBulk(List<CreateUserRequest> requests) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    assertUniqueWithinBatch(requests);
                    List<UserResponse> created = new ArrayList<>(requests.size());
                    for (CreateUserRequest request : requests) {
                        created.add(createOne(request));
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

    public Mono<UserResponse> getById(Long id) {
        return Mono.fromCallable(() -> UserMapper.toResponse(requireUser(id)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserDto> getContractById(Long id) {
        return Mono.fromCallable(() -> UserMapper.toContract(requireUser(id)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Page<UserResponse>> findAll(int page, int size) {
        return Mono.fromCallable(() -> {
                    Pagination.validate(page, size);
                    return userAccounts.findAll(PageRequest.of(page, size)).map(UserMapper::toResponse);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserResponse> update(Long id, UpdateUserRequest request, AuthenticatedUser actor) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    UserAccount user = requireUser(id);
                    if (!actor.isAdmin() && request.role() != user.role()) {
                        throw new AccessDeniedException("Пользователь не может менять собственную роль");
                    }
                    assertUnique(request.userName(), request.email(), id);
                    UserAccount updated = user.withProfile(
                            request.userName(),
                            UserMapper.normalizeEmail(request.email()),
                            request.role()
                    );
                    if (!user.userName().equals(updated.userName()) || user.role() != updated.role()) {
                        updated = updated.incrementTokenVersion();
                    }
                    return UserMapper.toResponse(userAccounts.save(updated));
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserResponse> updateStatus(Long id, UpdateUserStatusRequest request) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    UserAccount user = requireUser(id);
                    boolean enabled = request.enabled();
                    boolean locked = request.locked();
                    UserAccount updated = user;
                    if (user.enabled() != enabled || user.locked() != locked) {
                        updated = user.withStatus(enabled, locked).incrementTokenVersion();
                    }
                    return UserMapper.toResponse(userAccounts.save(updated));
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> changePassword(Long id, ChangePasswordRequest request) {
        return Mono.<Void>fromRunnable(() -> transactionTemplate.executeWithoutResult(status -> {
                    UserAccount user = requireUser(id);
                    if (!passwordHasher.matches(request.currentPassword(), user.passwordHash())) {
                        throw new AuthenticationFailedException("Неверный текущий пароль");
                    }
                    userAccounts.save(user.withPassword(passwordHasher.hash(request.newPassword()))
                            .incrementTokenVersion());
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

    private UserResponse createOne(CreateUserRequest request) {
        assertUnique(request.userName(), request.email(), null);
        UserAccount saved = userAccounts.save(new UserAccount(
                null,
                request.userName(),
                UserMapper.normalizeEmail(request.email()),
                passwordHasher.hash(request.password()),
                request.role(),
                true,
                false,
                0L
        ));
        return UserMapper.toResponse(saved);
    }

    private UserAccount requireUser(Long id) {
        return userAccounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: id=" + id));
    }

    private void assertUniqueWithinBatch(List<CreateUserRequest> requests) {
        Set<String> names = new HashSet<>();
        Set<String> emails = new HashSet<>();
        for (CreateUserRequest request : requests) {
            String userName = request.userName().trim().toLowerCase(Locale.ROOT);
            if (!names.add(userName)) {
                throw new ConflictException("Дубликат имени пользователя в запросе: " + request.userName());
            }
            if (request.email() == null || request.email().isBlank()) {
                continue;
            }
            String email = request.email().trim().toLowerCase(Locale.ROOT);
            if (!emails.add(email)) {
                throw new ConflictException("Дубликат email в запросе: " + request.email());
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
