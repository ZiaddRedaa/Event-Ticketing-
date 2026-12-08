package com.ticket.ticket.controller;

import com.ticket.ticket.dto.TicketReservationRequest;
import com.ticket.ticket.service.TicketService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/internal/ticket-reservations")
public class TicketReservationController {
    private final TicketService tickets;
    private final byte[] serviceKey;

    public TicketReservationController(TicketService tickets, @Value("${services.booking-key}") String serviceKey) {
        this.tickets = tickets;
        this.serviceKey = serviceKey.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping
    public ReservationResponse reserve(@RequestHeader("X-Booking-Service-Key") String requestKey,
                                       @Valid @RequestBody TicketReservationRequest request) {
        verifyServiceKey(requestKey);
        return new ReservationResponse(tickets.reserve(request));
    }

    @PostMapping("/release")
    public ReservationResponse release(@RequestHeader("X-Booking-Service-Key") String requestKey,
                                       @Valid @RequestBody TicketReservationRequest request) {
        verifyServiceKey(requestKey);
        return new ReservationResponse(tickets.release(request));
    }

    private void verifyServiceKey(String requestKey) {
        if (serviceKey.length == 0
            || !MessageDigest.isEqual(serviceKey, requestKey.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Booking service authorization required");
        }
    }

    public record ReservationResponse(String ticketTypeName) {
    }
}
