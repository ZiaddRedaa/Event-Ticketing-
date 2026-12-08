package com.ticket.ticket.dto;

import com.ticket.ticket.entity.TicketType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketTypeResponse(
    long id,
    long eventId,
    String name,
    BigDecimal price,
    int totalQuantity,
    int availableQuantity,
    LocalDateTime saleStart
) {
    public static TicketTypeResponse from(TicketType ticketType) {
        return new TicketTypeResponse(
            ticketType.getId(), ticketType.getEventId(), ticketType.getName(),
            ticketType.getPrice(), ticketType.getTotalQuantity(),
            ticketType.getAvailableQuantity(), ticketType.getSaleStart()
        );
    }
}
