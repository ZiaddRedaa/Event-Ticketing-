package com.ticket.ticket.service;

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
public class TicketEventClient {
    private final RestClient events;

    public TicketEventClient(@Value("${services.event-url}") String eventUrl) {
        var requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(3000);
        requests.setReadTimeout(5000);
        events = RestClient.builder().baseUrl(eventUrl).requestFactory(requests)
            .requestInterceptor(RequestId::forward).build();
    }

    public EventData published(long eventId) {
        return read(events.get().uri("/api/events/{id}", eventId));
    }

    public EventData owned(long eventId, String token) {
        return read(events.get().uri("/api/organizer/events/{id}", eventId)
            .headers(headers -> headers.setBearerAuth(token)));
    }

    private EventData read(RestClient.RequestHeadersSpec<?> request) {
        try {
            EventData event = request.retrieve().body(EventData.class);
            if (event != null && event.date() != null) {
                return event;
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().is4xxClientError()) {
                throw new ResponseStatusException(exception.getStatusCode(), "Event is unavailable");
            }
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Event service unavailable", exception);
        }
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Event service unavailable");
    }

    public record EventData(LocalDateTime date) {
    }
}
