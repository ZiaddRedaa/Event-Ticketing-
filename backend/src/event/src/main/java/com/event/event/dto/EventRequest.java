package com.event.event.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EventRequest(
    @NotBlank @Size(max = 100) String title,
    @NotBlank @Size(max = 255) String description,
    @NotBlank @Size(max = 100) String venue,
    @Positive Long categoryId,
    @Size(max = 100) String categoryName,
    @NotNull @Future LocalDateTime date,
    @NotNull LocalDateTime endDate
) {
}
