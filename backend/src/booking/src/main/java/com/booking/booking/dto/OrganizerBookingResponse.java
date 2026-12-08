package com.booking.booking.dto;

import com.booking.booking.entity.Booking;
import java.time.LocalDateTime;
import java.util.List;

public record OrganizerBookingResponse(
    long bookingId,
    long customerId,
    String customerName,
    LocalDateTime bookedAt,
    List<TicketLine> tickets
) {
    public static OrganizerBookingResponse from(Booking booking) {
        var line = new TicketLine(booking.getTicketTypeId(), booking.getTicketTypeName(), booking.getQuantity());
        return new OrganizerBookingResponse(booking.getId(), booking.getCustomerId(), booking.getCustomerName(),
            booking.getConfirmedAt(), List.of(line));
    }

    public record TicketLine(long ticketTypeId, String ticketTypeName, int quantity) {
    }
}
