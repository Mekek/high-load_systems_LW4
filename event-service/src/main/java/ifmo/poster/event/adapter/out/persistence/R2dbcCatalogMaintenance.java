package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.CatalogMaintenance;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcCatalogMaintenance implements CatalogMaintenance {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<Void> clearAll() {
        return databaseClient.sql("""
                        TRUNCATE TABLE
                            ticket_reservation_holds,
                            ticket_reservations,
                            ticket_waitlists,
                            event_registrations,
                            seats,
                            event_tags,
                            events,
                            tags,
                            ticket_types
                        RESTART IDENTITY CASCADE
                        """)
                .then();
    }
}
