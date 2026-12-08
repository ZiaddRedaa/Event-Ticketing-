package com.ticket.ticket.service;

import com.ticket.ticket.dto.TicketReservationRequest;
import com.ticket.ticket.dto.TicketTypeRequest;
import com.ticket.ticket.dto.TicketTypeResponse;
import com.ticket.ticket.entity.TicketType;
import com.ticket.ticket.repo.TicketTypeRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TicketService {
    private final TicketTypeRepository types;

    public TicketService(TicketTypeRepository types) {
        this.types = types;
    }

    public TicketTypeResponse create(long eventId, LocalDateTime eventStartsAt, TicketTypeRequest request) {
        if (!LocalDateTime.now().isBefore(eventStartsAt)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event has already started");
        }
        if (request.saleStart() != null && !request.saleStart().isBefore(eventStartsAt)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sales must start before the event");
        }
        TicketType type = new TicketType(
            eventId, request.name().strip(), request.price(), request.totalQuantity(), request.saleStart()
        );
        return TicketTypeResponse.from(types.save(type));
    }

    public List<TicketTypeResponse> list(long eventId) {
        return types.findAllByEventIdOrderById(eventId).stream().map(TicketTypeResponse::from).toList();
    }

    public String reserve(TicketReservationRequest request) {
        TicketType type = findType(request);

        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(request.eventStartsAt())
            || (type.getSaleStart() != null && now.isBefore(type.getSaleStart()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket sales are closed");
        }
        if (request.quantity() > type.getAvailableQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient ticket inventory");
        }

        type.reserve(request.quantity());
        types.save(type);
        return type.getName();
    }

    public String release(TicketReservationRequest request) {
        TicketType type = findType(request);
        if (request.quantity() > type.getTotalQuantity() - type.getAvailableQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot return more tickets than were reserved");
        }

        type.release(request.quantity());
        types.save(type);
        return type.getName();
    }

    private TicketType findType(TicketReservationRequest request) {
        return types.findByIdAndEventId(request.ticketTypeId(), request.eventId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket type not found for event"));
    }
}
