package ifmo.poster.order.config;

import ifmo.poster.order.application.OrderService;
import ifmo.poster.order.application.TicketService;
import ifmo.poster.order.application.port.out.EventCatalog;
import ifmo.poster.order.application.port.out.OrderStore;
import ifmo.poster.order.application.port.out.TicketQuery;
import ifmo.poster.order.application.port.out.UserDirectory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public OrderService orderService(
            UserDirectory userDirectory,
            EventCatalog eventCatalog,
            OrderStore orderStore
    ) {
        return new OrderService(userDirectory, eventCatalog, orderStore);
    }

    @Bean
    public TicketService ticketService(TicketQuery ticketQuery) {
        return new TicketService(ticketQuery);
    }
}
