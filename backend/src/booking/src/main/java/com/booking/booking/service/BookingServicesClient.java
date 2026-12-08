package com.booking.booking.service;

import com.booking.booking.dto.BookingRequest;
import com.booking.booking.entity.Booking;
import com.eventticketing.logging.RequestId;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class BookingServicesClient {
    private final RestClient auth;
    private final RestClient events;
    private final RestClient tickets;
    private final String bookingKey;

    public BookingServicesClient(@Value("${services.auth-url}") String authUrl,
                                 @Value("${services.event-url}") String eventUrl,
                                 @Value("${services.ticket-url}") String ticketUrl,
                                 @Value("${services.booking-key}") String bookingKey) {
        var requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(3000);
        requests.setReadTimeout(5000);
        var client = RestClient.builder().requestFactory(requests).requestInterceptor(RequestId::forward);
        auth = client.clone().baseUrl(authUrl).build();
        events = client.clone().baseUrl(eventUrl).build();
        tickets = client.baseUrl(ticketUrl).build();
        this.bookingKey = bookingKey;
    }

    public Profile customer(String token) {
        return read(auth.get().uri("/api/users/me").headers(headers -> headers.setBearerAuth(token)),
            Profile.class, "Auth");
    }

    public EventData publishedEvent(long eventId) {
        return read(events.get().uri("/api/events/{id}", eventId), EventData.class, "Event");
    }

    public void verifyOwnership(long eventId, String token) {
        read(events.get().uri("/api/organizer/events/{id}", eventId)
            .headers(headers -> headers.setBearerAuth(token)), EventData.class, "Event");
    }

    public Reservation reserve(BookingRequest request, LocalDateTime eventStartsAt, String token) {
        var body = new ReservationRequest(request.eventId(), request.ticketTypeId(), request.quantity(), eventStartsAt);
        return updateInventory("/internal/ticket-reservations", body, token);
    }

    public void release(Booking booking, String token) {
        var body = new ReservationRequest(booking.getEventId(), booking.getTicketTypeId(),
            booking.getQuantity(), booking.getEventStartsAt());
        updateInventory("/internal/ticket-reservations/release", body, token);
    }

    private Reservation updateInventory(String path, ReservationRequest body, String token) {
        if (bookingKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Booking service key is not configured");
        }
        return read(tickets.post().uri(path)
            .headers(headers -> headers.setBearerAuth(token))
            .header("X-Booking-Service-Key", bookingKey)
            .body(body), Reservation.class, "Ticket");
    }

    private <T> T read(RestClient.RequestHeadersSpec<?> request, Class<T> type, String service) {
        try {
            T response = request.retrieve().body(type);
            if (response != null) {
                return response;
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().is4xxClientError()) {
                throw new ResponseStatusException(exception.getStatusCode(), service + " service rejected the request");
            }
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, service + " service unavailable", exception);
        }
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, service + " service unavailable");
    }

    public record Profile(long id, String name, String role) {
    }

    public record EventData(LocalDateTime date) {
    }

    public record Reservation(String ticketTypeName) {
    }

    private record ReservationRequest(long eventId, long ticketTypeId, int quantity, LocalDateTime eventStartsAt) {
    }
}
