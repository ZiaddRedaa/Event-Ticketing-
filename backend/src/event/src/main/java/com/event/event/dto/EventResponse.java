package com.event.event.dto;

import com.event.event.entity.Event;
import com.event.event.entity.Status;
import java.time.LocalDateTime;

public record EventResponse(
    EventDetails event, Status status, Long approvedBy,
    LocalDateTime approvedAt, String rejectionReason
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
            EventDetails.from(event), event.getStatus(), event.getApprovedBy(),
            event.getApprovedAt(), event.getRejectionReason()
        );
    }
}
