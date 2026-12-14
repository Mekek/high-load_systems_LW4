package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.enums.RegistrationStatus;
import ifmo.poster.event.adapter.in.web.CreateRegistrationRequest;
import ifmo.poster.event.adapter.in.web.RegistrationResponse;
import ifmo.poster.event.adapter.in.web.UpdateRegistrationRequest;
import ifmo.poster.event.domain.EventRegistration;

public final class RegistrationMapper {

    private RegistrationMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    public static EventRegistration toEntity(CreateRegistrationRequest request) {
        RegistrationStatus status = request.status() == null ? RegistrationStatus.CONFIRMED : request.status();
        return new EventRegistration(request.userId(), request.eventId(), status);
    }

    public static void updateEntity(EventRegistration registration, UpdateRegistrationRequest request) {
        registration.changeStatus(request.status());
    }

    public static RegistrationResponse toResponse(EventRegistration registration) {
        return new RegistrationResponse(
                registration.getId(),
                registration.getUserId(),
                registration.getEventId(),
                registration.getRegistrationDate(),
                registration.getStatus()
        );
    }
}
