package com.ticket.ticket.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity 
@Table (name = "ticket_type")
public class TicketType {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "event_id",
        nullable = false
    )
    private long eventId ;
    
    @Column(
        nullable = false,
        length = 100,
        columnDefinition = "nvarchar(100)"
    )
    private String name;

    @Column (
        nullable = false,
        precision = 19,
        scale = 2
    )
    private BigDecimal price;
    @Column (
        name = "total_quantity"
    )
    private int totalQuantity ;

    @Column (
        name = "available_quantity"
    )
    private int availableQuantity ;
    
     @Column(
        name = "sale_start"
    )
    private LocalDateTime saleStart;

    protected TicketType() {
    }

    public TicketType(long eventId, String name, BigDecimal price, int totalQuantity,
                      LocalDateTime saleStart) {
        this.eventId = eventId;
        this.name = name;
        this.price = price;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
        this.saleStart = saleStart;
    }

    public Long getId() {
        return id;
    }

    public long getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public LocalDateTime getSaleStart() {
        return saleStart;
    }

    public void reserve(int quantity) {
        availableQuantity -= quantity;
    }

    public void release(int quantity) {
        availableQuantity += quantity;
    }
}
