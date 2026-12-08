package com.event.event.controller;

import com.event.event.dto.EventDetails;
import com.event.event.dto.EventPage;
import com.event.event.service.EventService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping
    public EventPage<EventDetails> list(
        @RequestParam(name = "title", required = false) String title,
        @RequestParam(name = "categoryId", required = false) Long categoryId,
        @RequestParam(name = "date", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return service.listPublished(title, categoryId, date, EventPage.request(page, size));
    }

    @GetMapping("/{id}")
    public EventDetails get(@PathVariable("id") long id) {
        return service.getPublished(id);
    }
}
