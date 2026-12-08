package com.ticket.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ticket.ticket.dto.TicketReservationRequest;
import com.ticket.ticket.entity.TicketType;
import com.ticket.ticket.repo.TicketTypeRepository;
import com.ticket.ticket.service.TicketService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:ticket-test;MODE=MSSQLServer",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
class TicketApplicationTests {
    @Autowired
    private TicketService tickets;

    @Autowired
    private TicketTypeRepository types;

    @Test
    void deductsAvailableStockAndRejectsTheNextReservationWhenSoldOut() {
        TicketType type = types.save(new TicketType(7, "General", BigDecimal.ZERO, 1, null));
        var request = new TicketReservationRequest(7L, type.getId(), 1, LocalDateTime.now().plusHours(1));

        assertEquals("General", tickets.reserve(request));
        var error = assertThrows(ResponseStatusException.class, () -> tickets.reserve(request));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(0, types.findById(type.getId()).orElseThrow().getAvailableQuantity());

        assertEquals("General", tickets.release(request));
        assertEquals(1, types.findById(type.getId()).orElseThrow().getAvailableQuantity());
        var overstock = assertThrows(ResponseStatusException.class, () -> tickets.release(request));
        assertEquals(HttpStatus.CONFLICT, overstock.getStatusCode());
        assertEquals("General", tickets.reserve(request));
    }
}
