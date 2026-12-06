package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.enums.WaitlistStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateWaitlistRequest(
        @NotNull WaitlistStatus status
) {
}
