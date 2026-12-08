package com.event.event.controller;

import com.event.event.dto.EventPage;
import com.event.event.dto.EventResponse;
import com.event.event.service.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/events")
public class AdminEventController {
    private final EventService service;

    public AdminEventController(EventService service) {
        this.service = service;
    }

    @GetMapping
    public EventPage<EventResponse> listPending(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return service.listPending(EventPage.request(page, size));
    }

    @PatchMapping("/{id}/approve")
    public EventResponse approve(@PathVariable("id") long id, @AuthenticationPrincipal Jwt jwt) {
        return service.approve(id, Long.parseLong(jwt.getSubject()));
    }

    @PatchMapping("/{id}/reject")
    public EventResponse reject(@PathVariable("id") long id, @Valid @RequestBody RejectRequest request) {
        return service.reject(id, request.reason());
    }

    public record RejectRequest(@NotBlank @Size(max = 255) String reason) {
    }
}
