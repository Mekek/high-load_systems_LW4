package ifmo.poster.notification.adapter.in.kafka;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.notification.application.port.in.NotificationUseCase;
import java.util.Map;
import org.junit.jupiter.api.Test;

class NotificationEventListenerTest {

    @Test
    void passesKafkaEventToUseCase() {
        NotificationUseCase useCase = mock(NotificationUseCase.class);
        NotificationEventListener listener = new NotificationEventListener(useCase);
        DomainEvent event = DomainEvent.of("FILE_UPLOADED", 2L, Map.of("message", "file"));

        listener.onEvent(event);

        verify(useCase).accept(event);
    }
}
