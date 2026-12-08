package com.booking.booking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking",
    indexes = {
        @Index(name = "ix_booking_event", columnList = "event_id, confirmed_at, id"),
        @Index(name = "ix_booking_customer", columnList = "customer_id, confirmed_at, id")
    })
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private long customerId;

    @Column(nullable = false, length = 100, columnDefinition = "nvarchar(100)")
    private String customerName;

    @Column(name = "event_id", nullable = false)
    private long eventId;

    @Column(nullable = false)
    private LocalDateTime eventStartsAt;

    @Column(nullable = false)
    private long ticketTypeId;

    @Column(nullable = false)
    private int quantity;

    @Column(length = 100, columnDefinition = "nvarchar(100)")
    private String ticketTypeName;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    private LocalDateTime cancelledAt;

    protected Booking() {
    }

    public Booking(long customerId, String customerName, long eventId, LocalDateTime eventStartsAt,
                   long ticketTypeId, String ticketTypeName, int quantity, LocalDateTime confirmedAt) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.eventId = eventId;
        this.eventStartsAt = eventStartsAt;
        this.ticketTypeId = ticketTypeId;
        this.ticketTypeName = ticketTypeName;
        this.quantity = quantity;
        this.confirmedAt = confirmedAt;
    }

    public Long getId() {
        return id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public long getEventId() {
        return eventId;
    }

    public LocalDateTime getEventStartsAt() {
        return eventStartsAt;
    }

    public long getTicketTypeId() {
        return ticketTypeId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getTicketTypeName() {
        return ticketTypeName;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void cancel(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
}
