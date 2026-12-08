package com.booking.booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingRequest(
    @NotNull @Positive Long eventId,
    @NotNull @Positive Long ticketTypeId,
    @NotNull @Positive @Max(1) Integer quantity
) {
}
