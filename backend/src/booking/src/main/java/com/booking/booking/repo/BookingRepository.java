package com.booking.booking.repo;

import com.booking.booking.entity.Booking;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {
    Optional<Booking> findByIdAndCustomerId(long id, long customerId);

    Page<Booking> findByCustomerIdAndConfirmedAtNotNull(long customerId, Pageable page);

    default boolean hasActiveBooking(long customerId, long eventId) {
        return exists(activeForEvent(eventId).and((booking, query, criteria) ->
            criteria.equal(booking.get("customerId"), customerId)));
    }

    default Page<Booking> findActiveEventBookings(long eventId, Pageable page) {
        return findAll(activeForEvent(eventId), page);
    }

    private static Specification<Booking> activeForEvent(long eventId) {
        return (booking, query, criteria) -> criteria.and(
            criteria.equal(booking.get("eventId"), eventId),
            criteria.isNotNull(booking.get("confirmedAt")),
            criteria.isNull(booking.get("cancelledAt"))
        );
    }
}
