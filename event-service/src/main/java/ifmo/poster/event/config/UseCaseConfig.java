package ifmo.poster.event.config;

import ifmo.poster.event.application.EventService;
import ifmo.poster.event.application.RegistrationService;
import ifmo.poster.event.application.ReservationService;
import ifmo.poster.event.application.SeatService;
import ifmo.poster.event.application.TagService;
import ifmo.poster.event.application.TicketTypeService;
import ifmo.poster.event.application.WaitlistService;
import ifmo.poster.event.application.port.out.CatalogMaintenance;
import ifmo.poster.event.application.port.out.EventRecords;
import ifmo.poster.event.application.port.out.EventSettings;
import ifmo.poster.event.application.port.out.EventTagRecords;
import ifmo.poster.event.application.port.out.ReactiveTransactionRunner;
import ifmo.poster.event.application.port.out.RegistrationRecords;
import ifmo.poster.event.application.port.out.ReservationHoldRecords;
import ifmo.poster.event.application.port.out.ReservationRecords;
import ifmo.poster.event.application.port.out.SeatRecords;
import ifmo.poster.event.application.port.out.TagRecords;
import ifmo.poster.event.application.port.out.TicketTypeRecords;
import ifmo.poster.event.application.port.out.WaitlistRecords;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public TagService tagService(TagRecords tagRecords) {
        return new TagService(tagRecords);
    }

    @Bean
    public TicketTypeService ticketTypeService(TicketTypeRecords ticketTypeRecords) {
        return new TicketTypeService(ticketTypeRecords);
    }

    @Bean
    public EventService eventService(
            EventRecords eventRecords,
            EventTagRecords eventTagRecords,
            TagRecords tagRecords,
            SeatRecords seatRecords,
            TicketTypeRecords ticketTypeRecords,
            TagService tagService,
            ReactiveTransactionRunner transactionRunner,
            CatalogMaintenance catalogMaintenance,
            EventSettings eventSettings
    ) {
        return new EventService(
                eventRecords,
                eventTagRecords,
                tagRecords,
                seatRecords,
                ticketTypeRecords,
                tagService,
                transactionRunner,
                catalogMaintenance,
                eventSettings
        );
    }

    @Bean
    public SeatService seatService(SeatRecords seatRecords, EventService eventService) {
        return new SeatService(seatRecords, eventService);
    }

    @Bean
    public RegistrationService registrationService(
            RegistrationRecords registrationRecords,
            EventService eventService,
            ReactiveTransactionRunner transactionRunner
    ) {
        return new RegistrationService(registrationRecords, eventService, transactionRunner);
    }

    @Bean
    public WaitlistService waitlistService(
            WaitlistRecords waitlistRecords,
            EventService eventService,
            TicketTypeService ticketTypeService,
            ReactiveTransactionRunner transactionRunner
    ) {
        return new WaitlistService(waitlistRecords, eventService, ticketTypeService, transactionRunner);
    }

    @Bean
    public ReservationService reservationService(
            EventService eventService,
            TicketTypeService ticketTypeService,
            ReservationRecords reservationRecords,
            ReservationHoldRecords reservationHoldRecords,
            SeatRecords seatRecords,
            ReactiveTransactionRunner transactionRunner,
            EventSettings eventSettings
    ) {
        return new ReservationService(
                eventService,
                ticketTypeService,
                reservationRecords,
                reservationHoldRecords,
                seatRecords,
                transactionRunner,
                eventSettings
        );
    }
}
