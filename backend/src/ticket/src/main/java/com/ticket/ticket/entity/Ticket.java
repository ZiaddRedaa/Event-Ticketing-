package com.ticket.ticket.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "`ticket`")
public class Ticket {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        nullable = false,
        length = 100,
        columnDefinition = "nvarchar(100)"
    )
    private String name;

    @Column (
        name = "enent_id"
    )
    private long eventId ; 

    @Column (
        name = "booking_id"
    )
    private long bookingId ; 
    @Column (
        name = "customer_id"
    )
    private long customerId ; 

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;
}
