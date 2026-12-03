package ifmo.poster.notification.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ifmo.poster.notification.domain.Notification;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

class JpaNotificationAdapterTest {

    private final SpringDataNotificationRepository repository = mock(SpringDataNotificationRepository.class);
    private final JpaNotificationAdapter adapter = new JpaNotificationAdapter(repository);

    @Test
    void savesAndRestoresEveryField() {
        UUID sourceId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-02-03T04:05:06Z");
        Notification source = new Notification(12L, sourceId, 7L, "Title", "Message", true, createdAt);
        when(repository.save(any(NotificationEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(adapter.save(source)).isEqualTo(source);

        ArgumentCaptor<NotificationEntity> captor = ArgumentCaptor.forClass(NotificationEntity.class);
        verify(repository).save(captor.capture());
        NotificationEntity entity = captor.getValue();
        assertThat(entity.getId()).isEqualTo(12L);
        assertThat(entity.getSourceEventId()).isEqualTo(sourceId);
        assertThat(entity.getUserId()).isEqualTo(7L);
        assertThat(entity.getTitle()).isEqualTo("Title");
        assertThat(entity.getMessage()).isEqualTo("Message");
        assertThat(entity.isRead()).isTrue();
        assertThat(entity.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void delegatesLookupExistenceAndCounts() {
        UUID sourceId = UUID.randomUUID();
        NotificationEntity entity = entity(3L, sourceId, 8L);
        when(repository.existsBySourceEventId(sourceId)).thenReturn(true);
        when(repository.findById(3L)).thenReturn(Optional.of(entity));
        when(repository.count()).thenReturn(10L);
        when(repository.countByUserId(8L)).thenReturn(4L);

        assertThat(adapter.existsBySourceEventId(sourceId)).isTrue();
        assertThat(adapter.findById(3L)).contains(new Notification(
                3L, sourceId, 8L, "Title", "Message", false, entity.getCreatedAt()));
        assertThat(adapter.count(null)).isEqualTo(10L);
        assertThat(adapter.count(8L)).isEqualTo(4L);
    }

    @Test
    void selectsAdminOrUserPaginationQuery() {
        NotificationEntity first = entity(1L, UUID.randomUUID(), 7L);
        NotificationEntity second = entity(2L, UUID.randomUUID(), 8L);
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(first, second)));
        when(repository.findByUserIdOrderByCreatedAtDesc(any(Long.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(first)));

        assertThat(adapter.findAll(null, 0, 20)).extracting(Notification::id).containsExactly(1L, 2L);
        assertThat(adapter.findAll(7L, 0, 20)).extracting(Notification::id).containsExactly(1L);
    }

    private static NotificationEntity entity(Long id, UUID sourceId, Long userId) {
        return new NotificationEntity(id, sourceId, userId, "Title", "Message", false, Instant.now());
    }
}
