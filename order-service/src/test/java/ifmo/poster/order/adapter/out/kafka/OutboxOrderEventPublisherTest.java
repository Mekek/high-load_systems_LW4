package ifmo.poster.order.adapter.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.enums.OrderStatus;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.order.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.order.adapter.out.persistence.OutboxEventRepository;
import ifmo.poster.order.adapter.out.persistence.OutboxStatus;
import ifmo.poster.order.domain.CustomerOrder;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OutboxOrderEventPublisherTest {

    @Test
    void enqueuesOrderCreatedAndStatusChangedEvents() throws Exception {
        OutboxEventRepository repository = mock(OutboxEventRepository.class);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

        OutboxOrderEventPublisher publisher = new OutboxOrderEventPublisher(repository, objectMapper);
        CustomerOrder order = new CustomerOrder(100L, 55L, OrderStatus.CONFIRMED, LocalDateTime.now(), List.of());

        publisher.orderStatusChanged(order);

        ArgumentCaptor<OutboxEventEntity> captor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(repository).save(captor.capture());
        OutboxEventEntity saved = captor.getValue();
        assertThat(saved.getTopic()).isEqualTo(Topics.ORDER_EVENTS);
        assertThat(saved.getPartitionKey()).isEqualTo("55");
        assertThat(saved.getEventType()).isEqualTo("ORDER_CONFIRMED");
        assertThat(saved.getStatus()).isEqualTo(OutboxStatus.PENDING);

        DomainEvent decoded = objectMapper.readValue(saved.getPayload(), DomainEvent.class);
        assertThat(decoded.eventId()).isEqualTo(saved.getId());
        assertThat(decoded.userId()).isEqualTo(55L);
    }
}
