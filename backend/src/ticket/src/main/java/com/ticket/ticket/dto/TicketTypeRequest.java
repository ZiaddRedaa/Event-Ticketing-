package com.ticket.ticket.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketTypeRequest(
    @NotBlank
    @Size(max = 100) 
    String name,

    @NotNull
    @PositiveOrZero
    @Digits(integer = 17, fraction = 2) BigDecimal price,
    @NotNull @Positive
    Integer totalQuantity,
    LocalDateTime saleStart
) {
}
