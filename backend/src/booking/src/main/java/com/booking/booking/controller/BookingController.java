package com.booking.booking.controller;

import com.booking.booking.dto.BookingPage;
import com.booking.booking.dto.BookingRequest;
import com.booking.booking.dto.BookingResponse;
import com.booking.booking.dto.OrganizerBookingResponse;
import com.booking.booking.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return bookings.create(Long.parseLong(jwt.getSubject()), request, jwt.getTokenValue());
    }

    @GetMapping("/{bookingId}")
    public BookingResponse get(@PathVariable @Positive long bookingId, @AuthenticationPrincipal Jwt jwt) {
        return bookings.getOwn(bookingId, Long.parseLong(jwt.getSubject()));
    }

    @PostMapping("/{bookingId}/cancel")
    public BookingResponse cancel(@PathVariable @Positive long bookingId, @AuthenticationPrincipal Jwt jwt) {
        return bookings.cancel(bookingId, Long.parseLong(jwt.getSubject()), jwt.getTokenValue());
    }

    @GetMapping
    public BookingPage<BookingResponse> list(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size,
                                             @AuthenticationPrincipal Jwt jwt) {
        return bookings.listOwn(Long.parseLong(jwt.getSubject()), BookingPage.request(page, size));
    }

    @GetMapping("/events/{eventId}")
    public BookingPage<OrganizerBookingResponse> listForOrganizer(@PathVariable @Positive long eventId,
                                                                   @RequestParam(defaultValue = "0") int page,
                                                                   @RequestParam(defaultValue = "20") int size,
                                                                   @AuthenticationPrincipal Jwt jwt) {
        return bookings.listForOrganizer(eventId, jwt.getTokenValue(), BookingPage.request(page, size));
    }

    @GetMapping("/events/{eventId}/status")
    public boolean hasActiveBooking(@PathVariable @Positive long eventId, @AuthenticationPrincipal Jwt jwt) {
        return bookings.hasActiveBooking(Long.parseLong(jwt.getSubject()), eventId);
    }
}
