package ifmo.poster.event.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.enums.RegistrationStatus;
import ifmo.poster.contracts.enums.WaitlistStatus;
import ifmo.poster.contracts.exception.ConflictException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class EventDomainTest {

    @Test
    void eventNameValidatesAndTrims() {
        assertThat(new EventName("  Rock Fest  ").value()).isEqualTo("Rock Fest");
        assertThatThrownBy(() -> new EventName("  ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new EventName("ab")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void eventModerationAndVisibilityRulesWork() {
        Event event = new Event(
                new EventName("Concert"),
                "Live show",
                "Arena",
                LocalDateTime.now().plusDays(1),
                null,
                null
        );
        assertThat(event.getStatus()).isEqualTo(EventStatus.PENDING);
        assertThat(event.isVisibleTo(false)).isFalse();
        assertThat(event.isVisibleTo(true)).isTrue();

        event.moderate(EventStatus.ACTIVE, null);
        assertThat(event.isActive()).isTrue();
        assertThat(event.isVisibleTo(false)).isTrue();
        assertThat(event.getBlockReason()).isNull();

        event.moderate(EventStatus.BLOCKED, "  Violation  ");
        assertThat(event.getStatus()).isEqualTo(EventStatus.BLOCKED);
        assertThat(event.getBlockReason()).isEqualTo("Violation");

        assertThatThrownBy(() -> event.block("   ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> event.moderate(EventStatus.PENDING, null))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void seatReservationAndReleaseEnforceAvailability() {
        Seat seat = Seat.createDefault(1L, 2L, "A", 1, "VIP");
        assertThat(seat.isAvailable()).isTrue();

        seat.reserve("res-1");
        assertThat(seat.isAvailable()).isFalse();
        assertThatThrownBy(() -> seat.reserve("res-2")).isInstanceOf(ConflictException.class);

        seat.release();
        assertThat(seat.isAvailable()).isTrue();
    }

    @Test
    void otherDomainEntitiesEnforceInvariants() {
        Tag tag = new Tag("  jazz ");
        assertThat(tag.getName()).isEqualTo("jazz");
        tag.rename("rock");
        assertThat(tag.getName()).isEqualTo("rock");

        TicketType type = new TicketType("VIP", BigDecimal.valueOf(100));
        type.update("VIP+", BigDecimal.valueOf(150));
        assertThat(type.getTypeName()).isEqualTo("VIP+");
        assertThat(type.getPrice()).isEqualByComparingTo("150");
        assertThatThrownBy(() -> new TicketType("VIP", BigDecimal.valueOf(-1)))
                .isInstanceOf(IllegalArgumentException.class);

        TicketReservation reservation = new TicketReservation("pub-1", 1L, 2L, 2, BigDecimal.TEN);
        assertThat(reservation.isCancelled()).isFalse();
        reservation.cancel();
        assertThat(reservation.isCancelled()).isTrue();

        EventRegistration registration = new EventRegistration(1L, 2L, RegistrationStatus.CONFIRMED);
        registration.changeStatus(RegistrationStatus.CANCELED);
        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.CANCELED);

        TicketWaitlist waitlist = new TicketWaitlist(1L, 2L, 3L, WaitlistStatus.WAITING);
        waitlist.changeStatus(WaitlistStatus.CANCELLED);
        assertThat(waitlist.getStatus()).isEqualTo(WaitlistStatus.CANCELLED);
    }
}
