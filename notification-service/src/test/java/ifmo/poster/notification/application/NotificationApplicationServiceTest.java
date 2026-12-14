package ifmo.poster.notification.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.notification.application.port.out.NotificationRepository;
import ifmo.poster.notification.domain.Notification;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import ifmo.poster.contracts.exception.ForbiddenException;

class NotificationApplicationServiceTest {
    private final MemoryRepository repository = new MemoryRepository();
    private final NotificationApplicationService service = new NotificationApplicationService(
            repository, value -> { }, java.util.function.Supplier::get);

    @Test
    void createsOnlyOneNotificationForRepeatedKafkaEvent() {
        DomainEvent event = DomainEvent.of("ORDER_CREATED", 7L, Map.of("message", "Заказ №10"));
        service.accept(event);
        service.accept(event);
        assertThat(repository.values).hasSize(1);
        assertThat(repository.values.getFirst().title()).isEqualTo("Заказ создан");
    }

    @Test
    void ownerCanReadAndAnotherUserCannot() {
        service.accept(DomainEvent.of("FILE_UPLOADED", 7L, Map.of()));
        Notification notification = repository.values.getFirst();
        assertThat(service.get(notification.id(), 7L, false)).isEqualTo(notification);
        assertThatThrownBy(() -> service.get(notification.id(), 8L, false))
                .isInstanceOf(ForbiddenException.class);
        assertThat(service.markRead(notification.id(), 7L, false).read()).isTrue();
    }

    private static final class MemoryRepository implements NotificationRepository {
        private final List<Notification> values = new ArrayList<>();
        public boolean existsBySourceEventId(UUID id) { return values.stream().anyMatch(v -> v.sourceEventId().equals(id)); }
        public Notification save(Notification value) {
            Notification saved = value.id() == null
                    ? new Notification((long) values.size() + 1, value.sourceEventId(), value.userId(), value.title(), value.message(), value.read(), value.createdAt())
                    : value;
            values.removeIf(v -> v.id().equals(saved.id()));
            values.add(saved);
            return saved;
        }
        public Optional<Notification> findById(Long id) { return values.stream().filter(v -> v.id().equals(id)).findFirst(); }
        public List<Notification> findAll(Long userId, int page, int size) { return values.stream().filter(v -> userId == null || v.userId().equals(userId)).toList(); }
        public long count(Long userId) { return findAll(userId, 0, 50).size(); }
    }
}
