package ifmo.poster.user.adapter.in.web;

import jakarta.validation.constraints.NotNull;

/**
 * Входной HTTP-контракт: оба флага обязательны в теле запроса.
 * {@code Boolean} + {@code @NotNull}, чтобы отсутствие поля давало 400, а не тихий {@code false}.
 */
public record UpdateUserStatusRequest(
        @NotNull Boolean enabled,
        @NotNull Boolean locked
) {
}
