package ifmo.poster.order.domain;

public record OrderItemDraft(Long eventId, Long ticketTypeId, int quantity) {
}
