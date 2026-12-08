package com.booking.booking;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.booking.booking.entity.Booking;
import com.booking.booking.repo.BookingRepository;
import com.booking.booking.service.BookingServicesClient;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:booking-test;MODE=MSSQLServer",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class BookingApplicationTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookingRepository bookings;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private BookingServicesClient services;

    @Test
    void limitsBookingsAndLetsOnlyTheCustomerReturnTheirTicket() throws Exception {
        authenticate("customer", "11", "CLIENT");
        authenticate("owner", "9", "ORGANIZER");
        authenticate("other-organizer", "10", "ORGANIZER");
        authenticate("other-customer", "12", "CLIENT");
        when(services.customer("customer")).thenReturn(new BookingServicesClient.Profile(11, "Mona", "CLIENT"));
        when(services.publishedEvent(7)).thenReturn(
            new BookingServicesClient.EventData(LocalDateTime.now().plusHours(1))
        );
        when(services.reserve(any(), any(), eq("customer")))
            .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT))
            .thenReturn(new BookingServicesClient.Reservation("General"));
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND))
            .when(services).verifyOwnership(7, "other-organizer");

        var multipleTickets = post("/api/bookings")
            .header("Authorization", "Bearer customer")
            .contentType("application/json")
            .content("{\"eventId\":7,\"ticketTypeId\":3,\"quantity\":2}");
        mvc.perform(multipleTickets).andExpect(status().isBadRequest());
        var request = post("/api/bookings")
            .header("Authorization", "Bearer customer")
            .contentType("application/json")
            .content("{\"eventId\":7,\"ticketTypeId\":3,\"quantity\":1}");
        mvc.perform(request).andExpect(status().isConflict());
        mvc.perform(get("/api/bookings/events/7").header("Authorization", "Bearer owner"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));

        var created = mvc.perform(request).andExpect(status().isCreated()).andExpect(jsonPath("$.quantity").value(1))
            .andReturn();
        Number bookingId = JsonPath.read(created.getResponse().getContentAsString(), "$.bookingId");
        var secondTicket = post("/api/bookings")
            .header("Authorization", "Bearer customer")
            .contentType("application/json")
            .content("{\"eventId\":7,\"ticketTypeId\":4,\"quantity\":1}");
        mvc.perform(secondTicket).andExpect(status().isConflict());
        mvc.perform(get("/api/bookings/events/7").header("Authorization", "Bearer owner"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].customerName").value("Mona"))
            .andExpect(jsonPath("$.content[0].tickets[0].quantity").value(1));
        mvc.perform(get("/api/bookings/events/7").header("Authorization", "Bearer other-organizer"))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/bookings/events/7").header("Authorization", "Bearer customer"))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/bookings").header("Authorization", "Bearer other-customer"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));

        String cancelPath = "/api/bookings/" + bookingId + "/cancel";
        mvc.perform(post(cancelPath).header("Authorization", "Bearer other-customer"))
            .andExpect(status().isNotFound());
        mvc.perform(post(cancelPath).header("Authorization", "Bearer customer"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.cancelledAt").isString());
        mvc.perform(post(cancelPath).header("Authorization", "Bearer customer"))
            .andExpect(status().isOk());
        verify(services).release(any(), eq("customer"));
        mvc.perform(get("/api/bookings/events/7").header("Authorization", "Bearer owner"))
            .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(secondTicket).andExpect(status().isCreated());
    }

    @Test
    void refusesToReturnTicketsAfterEventStarts() throws Exception {
        authenticate("late-customer", "15", "CLIENT");
        var startedAt = LocalDateTime.now().minusMinutes(10);
        var booking = bookings.save(new Booking(15, "Dina", 8, startedAt, 3, "General", 1, startedAt.minusHours(1)));
        mvc.perform(post("/api/bookings/{id}/cancel", booking.getId())
            .header("Authorization", "Bearer late-customer")).andExpect(status().isConflict());
        verify(services, never()).release(any(), any());
    }

    private void authenticate(String token, String subject, String role) {
        when(jwtDecoder.decode(token)).thenReturn(Jwt.withTokenValue(token)
            .header("alg", "RS256").subject(subject).claim("role", role).build());
    }
}
