package com.ticket.ticket.controller;

import com.ticket.ticket.dto.TicketTypeRequest;
import com.ticket.ticket.dto.TicketTypeResponse;
import com.ticket.ticket.service.TicketEventClient;
import com.ticket.ticket.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets/events/{eventId}/types")
public class TicketController {
    private final TicketService tickets;
    private final TicketEventClient events;

    public TicketController(TicketService tickets, TicketEventClient events) {
        this.tickets = tickets;
        this.events = events;
    }

    @GetMapping
    public List<TicketTypeResponse> list(@PathVariable @Positive long eventId) {
        events.published(eventId);
        return tickets.list(eventId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketTypeResponse create(@PathVariable @Positive long eventId,
                                     @Valid @RequestBody TicketTypeRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        var event = events.owned(eventId, jwt.getTokenValue());
        return tickets.create(eventId, event.date(), request);
    }
}
