package com.ticket.ticket.repo;

import com.ticket.ticket.entity.TicketType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketTypeRepository extends JpaRepository<TicketType, Long> {
    List<TicketType> findAllByEventIdOrderById(long eventId);

    Optional<TicketType> findByIdAndEventId(long id, long eventId);
}
