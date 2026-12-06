package ifmo.poster.contracts.exception;

/**
 * Отказ в доступе по правилу сценария. Это не тип Spring Security:
 * сценарий не должен зависеть от фреймворка, который рисует HTTP-ответ.
 */
public class ForbiddenException extends ApplicationException {

    public ForbiddenException(String message) {
        super(message);
    }
}
