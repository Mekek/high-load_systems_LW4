package ifmo.poster.user.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String userName,

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank String password
) {
}
