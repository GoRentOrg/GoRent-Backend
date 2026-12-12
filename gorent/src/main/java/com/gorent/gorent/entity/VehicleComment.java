package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A public comment left by a signed-in member under a vehicle. */
@Entity
@Table(name = "vehicle_comments")
public class VehicleComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Long id;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    /** null for a top-level comment; otherwise the id of the top-level comment this replies to. */
    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "body", nullable = false, length = 500)
    private String body;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long v) { this.vehicleId = v; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long a) { this.authorId = a; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long p) { this.parentId = p; }
    public String getBody() { return body; }
    public void setBody(String b) { this.body = b; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
