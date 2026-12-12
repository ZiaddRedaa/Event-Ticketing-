package com.event.event.controller;

import com.event.event.service.EventService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventImageController {
    private final EventService events;

    public EventImageController(EventService events) {
        this.events = events;
    }

    @GetMapping("/api/events/{id}/image")
    public ResponseEntity<Resource> publishedImage(@PathVariable("id") long id) {
        return imageResponse(events.getPublishedImage(id));
    }

    @GetMapping("/api/organizer/events/{id}/image")
    public ResponseEntity<Resource> organizerImage(@PathVariable("id") long id, @AuthenticationPrincipal Jwt jwt) {
        return imageResponse(events.getOwnImage(id, Long.parseLong(jwt.getSubject())));
    }

    private ResponseEntity<Resource> imageResponse(Resource image) {
        MediaType contentType = MediaTypeFactory.getMediaType(image)
            .filter(type -> "image".equals(type.getType()))
            .orElse(MediaType.APPLICATION_OCTET_STREAM);
        var response = ResponseEntity.ok().contentType(contentType)
            .header("Content-Security-Policy", "default-src 'none'; sandbox");
        if (MediaType.APPLICATION_OCTET_STREAM.equals(contentType)) {
            response.header(HttpHeaders.CONTENT_DISPOSITION, "attachment");
        }
        return response.body(image);
    }
}
