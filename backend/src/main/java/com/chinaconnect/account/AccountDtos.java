package com.chinaconnect.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AccountDtos {
    private AccountDtos() {}

    public record CreateAccount(
            @NotBlank @Size(max = 100) String displayName,
            @NotNull Platform platform,
            @Size(max = 100) String browserProfile,
            @Size(max = 1000) String note) {}

    public record UpdateAccount(
            @Size(max = 100) String displayName,
            Platform platform,
            @Size(max = 100) String browserProfile,
            @Size(max = 1000) String note,
            ConnectionStatus connectionStatus,
            @NotNull Integer version) {}

    /** sessionExpired: phiên đang mở quá số giờ cho phép (sessions.maxHours) → cần mở lại. */
    public record AccountView(Long id, String displayName, Platform platform, String browserProfile, String note,
                              ConnectionStatus connectionStatus, SessionStatus sessionStatus, boolean sessionExpired,
                              boolean needsVerification, boolean paused, Instant lastActiveAt, Instant sessionStartedAt,
                              Instant createdAt, Instant updatedAt, int version) {}

    public record SessionView(Long id, Instant startedAt, Instant endedAt, String endReason) {}

    public record CheckResult(String result, String message, AccountView account) {}
}
