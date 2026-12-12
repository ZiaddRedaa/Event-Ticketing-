package com.event.event.controller;

import com.event.event.dto.EventDetails;
import com.event.event.dto.EventPage;
import com.event.event.dto.EventRequest;
import com.event.event.dto.EventResponse;
import com.event.event.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/organizer/events")
public class OrganizerEventController {
    private final EventService service;

    public OrganizerEventController(EventService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(
        @Valid @RequestPart("event") EventRequest request,
        @RequestPart(name = "image", required = false) MultipartFile image,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.create(request, Long.parseLong(jwt.getSubject()), image);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public EventResponse update(
        @PathVariable("id") long id, @Valid @RequestBody EventRequest request, @AuthenticationPrincipal Jwt jwt
    ) {
        return updateWithImage(id, request, null, jwt);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EventResponse updateWithImage(
        @PathVariable("id") long id, @Valid @RequestPart("event") EventRequest request,
        @RequestPart(name = "image", required = false) MultipartFile image, @AuthenticationPrincipal Jwt jwt
    ) {
        return service.update(id, request, Long.parseLong(jwt.getSubject()), image);
    }

    @GetMapping("/{id}")
    public EventDetails get(@PathVariable("id") long id, @AuthenticationPrincipal Jwt jwt) {
        return service.getOwn(id, Long.parseLong(jwt.getSubject()));
    }

    @GetMapping
    public EventPage<EventResponse> list(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.listOwn(Long.parseLong(jwt.getSubject()), EventPage.request(page, size));
    }
}
