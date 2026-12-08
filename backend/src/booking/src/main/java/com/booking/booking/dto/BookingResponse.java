package com.booking.booking.dto;

import com.booking.booking.entity.Booking;
import java.time.LocalDateTime;

public record BookingResponse(
    long bookingId, long eventId, long ticketTypeId, String ticketTypeName,
    int quantity, LocalDateTime bookedAt, LocalDateTime cancelledAt
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
            booking.getId(), booking.getEventId(), booking.getTicketTypeId(),
            booking.getTicketTypeName(), booking.getQuantity(), booking.getConfirmedAt(), booking.getCancelledAt()
        );
    }
}
