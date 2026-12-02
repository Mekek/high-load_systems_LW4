package ifmo.poster.notification.adapter.in.kafka;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.notification.application.port.in.NotificationUseCase;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {
    private final NotificationUseCase useCase;

    public NotificationEventListener(NotificationUseCase useCase) {
        this.useCase = useCase;
    }

    @KafkaListener(topics = {Topics.ORDER_EVENTS, Topics.FILE_EVENTS})
    public void onEvent(DomainEvent event) {
        useCase.accept(event);
    }
}
