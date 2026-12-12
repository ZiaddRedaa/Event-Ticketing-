package com.event.event.service;

import com.event.event.dto.EventDetails;
import com.event.event.dto.EventPage;
import com.event.event.dto.EventRequest;
import com.event.event.dto.EventResponse;
import com.event.event.entity.Event;
import com.event.event.entity.Status;
import com.event.event.repo.EventRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.function.Supplier;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EventService {
    private final EventRepository events;
    private final CategoryService categories;
    private final EventImageStorage images;

    public EventService(EventRepository events, CategoryService categories, EventImageStorage images) {
        this.events = events;
        this.categories = categories;
        this.images = images;
    }

    public EventResponse create(EventRequest request, long organizerId, MultipartFile image) {
        validateDates(request);
        return save(image, () -> new Event(
            organizerId, categories.resolve(request.categoryId(), request.categoryName()),
            request.title().strip(), request.description().strip(),
            request.venue().strip(), request.date(), request.endDate()
        ));
    }

    public synchronized EventResponse update(long id, EventRequest request, long organizerId, MultipartFile image) {
        Event event = findOwn(id, organizerId);

        if (event.getStatus() != Status.PENDING && event.getStatus() != Status.REJECTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending or rejected events can be edited");
        }

        validateDates(request);
        return save(image, () -> {
            event.submit(
                categories.resolve(request.categoryId(), request.categoryName()),
                request.title().strip(), request.description().strip(),
                request.venue().strip(), request.date(), request.endDate()
            );
            return event;
        });
    }

    public EventPage<EventResponse> listOwn(long organizerId, Pageable pageable) {
        return EventPage.from(events.findAllByOrganizerId(organizerId, pageable).map(EventResponse::from));
    }

    public EventDetails getOwn(long id, long organizerId) {
        return EventDetails.from(findOwn(id, organizerId));
    }

    public Resource getOwnImage(long id, long organizerId) {
        return images.load(findOwn(id, organizerId).getImagePath());
    }

    public Resource getPublishedImage(long id) {
        return images.load(getPublished(id).imagePath());
    }

    public EventPage<EventResponse> listPending(Pageable pageable) {
        return EventPage.from(events.findAllByStatus(Status.PENDING, pageable).map(EventResponse::from));
    }

    public synchronized EventResponse approve(long id, long adminId) {
        Event event = findPendingForReview(id);
        event.approve(adminId);
        return EventResponse.from(events.save(event));
    }

    public synchronized EventResponse reject(long id, String reason) {
        Event event = findPendingForReview(id);
        event.reject(reason.strip());
        return EventResponse.from(events.save(event));
    }

    public EventPage<EventDetails> listPublished(String title, Long categoryId, LocalDate date, Pageable pageable) {
        String search = title == null ? "" : title.strip().toLowerCase(Locale.ROOT);
        LocalDateTime start = date == null ? null : date.atStartOfDay();
        LocalDateTime end = date == null ? null : start.plusDays(1);
        return EventPage.from(events.findPublished(Status.ACTIVE, search, categoryId, start, end, pageable)
            .map(EventDetails::from));
    }

    public EventDetails getPublished(long id) {
        return events.findByIdAndStatus(id, Status.ACTIVE)
            .map(EventDetails::from)
            .orElseThrow(this::eventNotFound);
    }

    private EventResponse save(MultipartFile image, Supplier<Event> prepareEvent) {
        if (image == null) {
            return EventResponse.from(events.save(prepareEvent.get()));
        }

        String path = images.store(image);
        String previousPath;
        Event saved;
        try {
            Event event = prepareEvent.get();
            previousPath = event.getImagePath();
            event.setImagePath(path);
            saved = events.saveAndFlush(event);
        } catch (RuntimeException failure) {
            images.delete(path);
            throw failure;
        }
        images.delete(previousPath);
        return EventResponse.from(saved);
    }

    private Event findOwn(long id, long organizerId) {
        return events.findById(id)
            .filter(event -> event.getOrganizerId() == organizerId)
            .orElseThrow(this::eventNotFound);
    }

    private Event findPendingForReview(long id) {
        Event event = events.findById(id).orElseThrow(this::eventNotFound);
        if (event.getStatus() != Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending events can be reviewed");
        }
        return event;
    }

    private void validateDates(EventRequest request) {
        if (!request.endDate().isAfter(request.date())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be after the start date");
        }
    }

    private ResponseStatusException eventNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
    }
}
