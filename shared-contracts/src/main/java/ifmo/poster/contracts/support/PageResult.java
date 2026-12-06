package ifmo.poster.contracts.support;

import java.util.List;

/**
 * Страница результата без Spring Data. Адаптер базы переводит свою страницу сюда,
 * сценарий и контроллер видят только содержимое и общее число записей.
 */
public record PageResult<T>(List<T> content, long totalElements) {
}
