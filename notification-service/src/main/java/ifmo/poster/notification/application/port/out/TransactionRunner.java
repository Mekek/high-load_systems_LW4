package ifmo.poster.notification.application.port.out;

import java.util.function.Supplier;

public interface TransactionRunner {

    <T> T inTransaction(Supplier<T> action);

    default void inTransactionVoid(Runnable action) {
        inTransaction(() -> {
            action.run();
            return null;
        });
    }
}
