package com.chinaconnect.notification;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {
    public enum Level { INFO, WARN, ERROR }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** null = gửi cho mọi người dùng. */
    @Column(name = "user_id") private Long userId;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR) @Column(nullable = false) private Level level;
    @Column(nullable = false) private String title;
    private String body;
    private String link;
    @Column(name = "read_at") private Instant readAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected Notification() {}

    public Notification(Long userId, Level level, String title, String body, String link) {
        this.userId = userId;
        this.level = level;
        this.title = title;
        this.body = body;
        this.link = link;
        this.createdAt = Instant.now();
    }

    public void markRead() { if (readAt == null) readAt = Instant.now(); }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Level getLevel() { return level; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getLink() { return link; }
    public Instant getReadAt() { return readAt; }
    public Instant getCreatedAt() { return createdAt; }
}
