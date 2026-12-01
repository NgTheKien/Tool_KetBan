package com.chinaconnect.account;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "account_sessions")
public class AccountSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "account_id", nullable = false) private Long accountId;
    @Column(name = "started_at", nullable = false) private Instant startedAt;
    @Column(name = "ended_at") private Instant endedAt;
    @Column(name = "end_reason") private String endReason;
    @Column(name = "opened_by") private Long openedBy;

    protected AccountSession() {}

    public AccountSession(Long accountId, Long openedBy, Instant startedAt) {
        this.accountId = accountId;
        this.openedBy = openedBy;
        this.startedAt = startedAt;
    }

    public void end(Instant at, String reason) {
        endedAt = at;
        endReason = reason;
    }

    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getEndedAt() { return endedAt; }
    public String getEndReason() { return endReason; }
    public Long getOpenedBy() { return openedBy; }
}
