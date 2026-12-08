package com.booking.booking.service;

import com.booking.booking.dto.BookingResponse;
import com.booking.booking.dto.BookingPage;
import com.booking.booking.dto.BookingRequest;
import com.booking.booking.dto.OrganizerBookingResponse;
import com.booking.booking.entity.Booking;
import com.booking.booking.repo.BookingRepository;
import java.time.LocalDateTime;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final BookingServicesClient services;

    public BookingService(BookingRepository bookings, BookingServicesClient services) {
        this.bookings = bookings;
        this.services = services;
    }

    public BookingResponse create(long customerId, BookingRequest request, String token) {
        var customer = services.customer(token);
        if (customer.id() != customerId || !"CLIENT".equals(customer.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer account required");
        }
        if (bookings.hasActiveBooking(customerId, request.eventId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have a booking for this event");
        }

        var event = services.publishedEvent(request.eventId());
        if (!LocalDateTime.now().isBefore(event.date())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event has already started");
        }

        var reservation = services.reserve(request, event.date(), token);
        var booking = new Booking(customerId, customer.name(), request.eventId(), event.date(), request.ticketTypeId(),
            reservation.ticketTypeName(), request.quantity(), LocalDateTime.now());
        return BookingResponse.from(bookings.save(booking));
    }

    public BookingResponse getOwn(long id, long customerId) {
        return BookingResponse.from(findOwnBooking(id, customerId));
    }

    public BookingResponse cancel(long id, long customerId, String token) {
        Booking booking = findOwnBooking(id, customerId);
        if (booking.getCancelledAt() != null) {
            return BookingResponse.from(booking);
        }

        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(booking.getEventStartsAt())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event has already started");
        }

        services.release(booking, token);
        booking.cancel(now);
        return BookingResponse.from(bookings.save(booking));
    }

    public BookingPage<BookingResponse> listOwn(long customerId, Pageable page) {
        return BookingPage.from(
            bookings.findByCustomerIdAndConfirmedAtNotNull(customerId, page).map(BookingResponse::from)
        );
    }

    public BookingPage<OrganizerBookingResponse> listForOrganizer(long eventId, String token, Pageable page) {
        services.verifyOwnership(eventId, token);
        return BookingPage.from(
            bookings.findActiveEventBookings(eventId, page)
                .map(OrganizerBookingResponse::from)
        );
    }

    private Booking findOwnBooking(long id, long customerId) {
        return bookings.findByIdAndCustomerId(id, customerId)
            .filter(booking -> booking.getConfirmedAt() != null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }
}
