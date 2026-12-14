package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.ReactiveTransactionRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Component
public class SpringReactiveTransactionRunner implements ReactiveTransactionRunner {

    private final TransactionalOperator transactionalOperator;

    public SpringReactiveTransactionRunner(TransactionalOperator transactionalOperator) {
        this.transactionalOperator = transactionalOperator;
    }

    @Override
    public <T> Mono<T> inTransaction(Mono<T> pipeline) {
        return transactionalOperator.transactional(pipeline);
    }
}
