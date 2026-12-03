package ifmo.poster.event.adapter.out.persistence;

import java.util.function.Supplier;
import org.springframework.beans.BeanUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

final class PersistenceCopies {

    private PersistenceCopies() {
    }

    static <S, T> T copy(S source, Supplier<T> factory) {
        T target = factory.get();
        BeanUtils.copyProperties(source, target);
        return target;
    }

    static <S, T> Mono<T> map(Mono<S> source, Supplier<T> factory) {
        return source.map(row -> copy(row, factory));
    }

    static <S, T> Flux<T> map(Flux<S> source, Supplier<T> factory) {
        return source.map(row -> copy(row, factory));
    }
}
