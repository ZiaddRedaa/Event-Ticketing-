package com.event.event.repo;

import com.event.event.entity.Event;
import com.event.event.entity.Status;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {
    Optional<Event> findByIdAndStatus(long id, Status status);

    @EntityGraph(attributePaths = "category")
    Page<Event> findAllByOrganizerId(long organizerId, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Event> findAllByStatus(Status status, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    @Query("""
        select e from Event e
        where e.status = :status
          and (:title is null or locate(:title, lower(e.title)) > 0)
          and (:categoryId is null or e.category.id = :categoryId)
          and (:start is null or e.date >= :start)
          and (:end is null or e.date < :end)
        """)
    Page<Event> findPublished(
        @Param("status") Status status,
        @Param("title") String title,
        @Param("categoryId") Long categoryId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end,
        Pageable pageable
    );
}
