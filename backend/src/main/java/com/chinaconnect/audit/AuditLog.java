package com.chinaconnect.audit;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    @Column(nullable = false) private String action;
    @Column(nullable = false) private String entity;
    @Column(name = "entity_id") private String entityId;
    private String detail;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected AuditLog() {}

    public AuditLog(String username, String action, String entity, String entityId, String detail) {
        this.username = username;
        this.action = action;
        this.entity = entity;
        this.entityId = entityId;
        this.detail = detail == null ? null : detail.substring(0, Math.min(1000, detail.length()));
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public String getEntity() { return entity; }
    public String getEntityId() { return entityId; }
    public String getDetail() { return detail; }
    public Instant getCreatedAt() { return createdAt; }
}
