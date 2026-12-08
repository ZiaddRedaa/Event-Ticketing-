package com.ticket.ticket.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record TicketReservationRequest(
    @NotNull @Positive Long eventId,
    @NotNull @Positive Long ticketTypeId,
    @NotNull @Positive Integer quantity,
    @NotNull LocalDateTime eventStartsAt
) {
}
