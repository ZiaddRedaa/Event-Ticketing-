package com.event.event.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "event")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private long organizerId;

    private Long approvedBy;

    @Column(nullable = false, length = 100, columnDefinition = "nvarchar(100)")
    private String title;

    @Column(nullable = false, length = 255, columnDefinition = "nvarchar(255)")
    private String description;

    @Column(length = 255, columnDefinition = "nvarchar(255)")
    private String rejectionReason;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 100, columnDefinition = "nvarchar(100)")
    private String venue;

    @Column(nullable = false)
    private LocalDateTime date;

    private LocalDateTime endDate;

    @Column(length = 80)
    private String imagePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    protected Event() {
    }

    public Event(long organizerId, Category category, String title, String description,
                 String venue, LocalDateTime date, LocalDateTime endDate) {
        this.organizerId = organizerId;
        submit(category, title, description, venue, date, endDate);
    }

    public void submit(Category category, String title, String description,
                       String venue, LocalDateTime date, LocalDateTime endDate) {
        this.category = category;
        this.title = title;
        this.description = description;
        this.venue = venue;
        this.date = date;
        this.endDate = endDate;
        status = Status.PENDING;
        rejectionReason = null;
    }

    public void approve(long adminId) {
        status = Status.ACTIVE;
        approvedBy = adminId;
        approvedAt = LocalDateTime.now();
    }

    public void reject(String reason) {
        status = Status.REJECTED;
        rejectionReason = reason;
    }

    public Long getId() {
        return id;
    }

    public long getOrganizerId() {
        return organizerId;
    }

    public Category getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getVenue() {
        return venue;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Status getStatus() {
        return status;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
