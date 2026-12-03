package ifmo.poster.event.application.port.out;

import reactor.core.publisher.Mono;

public interface CatalogMaintenance {

    Mono<Void> clearAll();
}
