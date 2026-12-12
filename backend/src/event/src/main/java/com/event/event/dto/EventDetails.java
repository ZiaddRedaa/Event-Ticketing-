package com.event.event.dto;

import com.event.event.entity.Event;
import com.event.event.entity.Status;
import java.time.LocalDateTime;

public record EventDetails(
    long id, long organizerId, String title, String description, String venue,
    CategoryResponse category, LocalDateTime date, LocalDateTime endDate, String imagePath, Status status
) {
    public static EventDetails from(Event event) {
        return new EventDetails(
            event.getId(), event.getOrganizerId(), event.getTitle(),
            event.getDescription(), event.getVenue(), CategoryResponse.from(event.getCategory()),
            event.getDate(), event.getEndDate(), event.getImagePath(), event.getStatus()
        );
    }
}
