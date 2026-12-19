package org.example.tasktracker.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_log")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "change_type", nullable = false)
    private String changeType;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private Integer entityId;

    @Column(nullable = false)
    private String details;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    public AuditLog(String changeType, String entityType, Integer entityId, String details, Instant changedAt) {
        this.changeType = changeType;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
        this.changedAt = changedAt;
    }

    protected AuditLog() {}

    public Integer getId() {
        return id;
    }

    public String getChangeType() {
        return changeType;
    }

    public String getEntityType() {
        return entityType;
    }

    public Integer getEntityId() {
        return entityId;
    }

    public String getDetails() {
        return details;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public ZonedDateTime getChangedAtLocal() {
        return changedAt.atZone(ZoneId.systemDefault());
    }
}
