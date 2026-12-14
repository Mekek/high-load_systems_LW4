package ifmo.poster.order.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnExpression("'${messaging.kafka.enabled:true}' == 'true' and '${outbox.relay.enabled:true}' == 'true'")
public class OutboxConfig {
}
