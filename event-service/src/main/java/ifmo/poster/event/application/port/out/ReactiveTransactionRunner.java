package ifmo.poster.event.application.port.out;

import reactor.core.publisher.Mono;

public interface ReactiveTransactionRunner {

    <T> Mono<T> inTransaction(Mono<T> pipeline);
}
