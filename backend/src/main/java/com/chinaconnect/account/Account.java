package com.chinaconnect.account;

import com.chinaconnect.common.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "accounts")
public class Account extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "display_name", nullable = false) private String displayName;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR) @Column(nullable = false) private Platform platform;
    /** Tên hồ sơ Chrome riêng của tài khoản này (để người vận hành mở đúng hồ sơ). */
    @Column(name = "browser_profile") private String browserProfile;
    private String note;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR) @Column(name = "connection_status", nullable = false)
    private ConnectionStatus connectionStatus = ConnectionStatus.UNKNOWN;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR) @Column(name = "session_status", nullable = false)
    private SessionStatus sessionStatus = SessionStatus.CLOSED;
    @Column(name = "needs_verification", nullable = false) private boolean needsVerification;
    @Column(nullable = false) private boolean paused;
    @Column(name = "last_active_at") private Instant lastActiveAt;
    @Column(name = "owner_user_id") private Long ownerUserId;
    @Version private int version;

    protected Account() {}

    public Account(String displayName, Platform platform) {
        this.displayName = displayName;
        this.platform = platform;
    }

    public Long getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Platform getPlatform() { return platform; }
    public String getBrowserProfile() { return browserProfile; }
    public String getNote() { return note; }
    public ConnectionStatus getConnectionStatus() { return connectionStatus; }
    public SessionStatus getSessionStatus() { return sessionStatus; }
    public boolean isNeedsVerification() { return needsVerification; }
    public boolean isPaused() { return paused; }
    public Instant getLastActiveAt() { return lastActiveAt; }
    public Long getOwnerUserId() { return ownerUserId; }
    public int getVersion() { return version; }

    public void setDisplayName(String v) { displayName = v; }
    public void setPlatform(Platform v) { platform = v; }
    public void setBrowserProfile(String v) { browserProfile = v; }
    public void setNote(String v) { note = v; }
    public void setConnectionStatus(ConnectionStatus v) {
        connectionStatus = v;
        needsVerification = v == ConnectionStatus.NEEDS_VERIFICATION;
    }
    public void setSessionStatus(SessionStatus v) { sessionStatus = v; }
    public void setPaused(boolean v) { paused = v; }
    public void setLastActiveAt(Instant v) { lastActiveAt = v; }
    public void setOwnerUserId(Long v) { ownerUserId = v; }
}
