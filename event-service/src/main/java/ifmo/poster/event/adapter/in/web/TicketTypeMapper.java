package ifmo.poster.event.adapter.in.web;

import ifmo.poster.event.adapter.in.web.CreateTicketTypeRequest;
import ifmo.poster.event.adapter.in.web.TicketTypeResponse;
import ifmo.poster.event.adapter.in.web.UpdateTicketTypeRequest;
import ifmo.poster.event.domain.TicketType;

public final class TicketTypeMapper {

    private TicketTypeMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    public static TicketType toEntity(CreateTicketTypeRequest request) {
        TicketType ticketType = new TicketType();
        ticketType.setTypeName(request.typeName().trim());
        ticketType.setPrice(request.price());
        return ticketType;
    }

    public static void updateEntity(TicketType ticketType, UpdateTicketTypeRequest request) {
        ticketType.setTypeName(request.typeName().trim());
        ticketType.setPrice(request.price());
    }

    public static TicketTypeResponse toResponse(TicketType ticketType) {
        return new TicketTypeResponse(ticketType.getId(), ticketType.getTypeName(), ticketType.getPrice());
    }
}
