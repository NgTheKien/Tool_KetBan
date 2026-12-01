package com.chinaconnect.account;

import com.chinaconnect.audit.AuditService;
import com.chinaconnect.common.BusinessException;
import com.chinaconnect.security.AppUserRepository;
import com.chinaconnect.settings.SettingKey;
import com.chinaconnect.settings.SettingsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AccountServiceTest {
    static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

    AccountRepository accounts = mock(AccountRepository.class);
    AccountSessionRepository sessions = mock(AccountSessionRepository.class);
    AppUserRepository users = mock(AppUserRepository.class);
    SettingsService settings = mock(SettingsService.class);
    AuditService audit = mock(AuditService.class);
    AccountService service;

    @BeforeEach
    void setUp() {
        service = new AccountService(accounts, sessions, users, settings, audit,
                List.of(new ManualSessionAdapter()), Clock.fixed(NOW, ZoneOffset.UTC));
        when(settings.getInt(SettingKey.ACCOUNTS_MAX)).thenReturn(10);
        when(settings.getInt(SettingKey.SESSIONS_MAX_HOURS)).thenReturn(12);
        when(users.findByUsername(any())).thenReturn(Optional.empty());
        when(accounts.save(any())).thenAnswer(i -> withId(i.getArgument(0), 1L));
    }

    @Test
    void createRejectedAtLimit() {
        when(accounts.count()).thenReturn(10L);
        assertThatThrownBy(() -> service.create(new AccountDtos.CreateAccount("A", Platform.FACEBOOK, null, null), "admin"))
                .isInstanceOf(BusinessException.class).hasMessageContaining("giới hạn 10");
    }

    @Test
    void createRejectsDuplicateName() {
        when(accounts.existsByPlatformAndDisplayNameIgnoreCase(Platform.FACEBOOK, "Trang")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new AccountDtos.CreateAccount(" Trang ", Platform.FACEBOOK, null, null), "admin"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void openSessionBlockedWhenSystemPaused() {
        when(settings.isSystemPaused()).thenReturn(true);
        assertThatThrownBy(() -> service.openSession(1L, "admin"))
                .isInstanceOf(BusinessException.class).hasMessageContaining("tạm dừng");
        verify(sessions, never()).save(any());
    }

    @Test
    void openSessionBlockedWhenNeedsVerification() {
        Account a = account(SessionStatus.CLOSED);
        a.setConnectionStatus(ConnectionStatus.NEEDS_VERIFICATION);
        when(accounts.findById(1L)).thenReturn(Optional.of(a));
        assertThatThrownBy(() -> service.openSession(1L, "admin")).isInstanceOf(BusinessException.class);
    }

    @Test
    void openSessionEndsPreviousOpenSession() {
        Account a = account(SessionStatus.OPEN);
        AccountSession prev = new AccountSession(1L, null, NOW.minusSeconds(60));
        when(accounts.findById(1L)).thenReturn(Optional.of(a));
        when(sessions.findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(1L)).thenReturn(Optional.of(prev));
        service.openSession(1L, "admin");
        assertThat(prev.getEndedAt()).isEqualTo(NOW);
        assertThat(prev.getEndReason()).isEqualTo("REOPENED");
        assertThat(a.getSessionStatus()).isEqualTo(SessionStatus.OPEN);
    }

    @Test
    void resumeExpiredSessionClosesIt() {
        Account a = account(SessionStatus.PAUSED);
        AccountSession old = new AccountSession(1L, null, NOW.minusSeconds(13 * 3600));
        when(accounts.findById(1L)).thenReturn(Optional.of(a));
        when(sessions.findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(1L)).thenReturn(Optional.of(old));
        assertThatThrownBy(() -> service.resume(1L)).isInstanceOf(BusinessException.class).hasMessageContaining("quá thời gian");
        assertThat(a.getSessionStatus()).isEqualTo(SessionStatus.CLOSED);
        assertThat(old.getEndReason()).isEqualTo("EXPIRED");
    }

    @Test
    void viewMarksExpiredSession() {
        Account a = account(SessionStatus.OPEN);
        when(accounts.findById(1L)).thenReturn(Optional.of(a));
        when(sessions.findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(1L))
                .thenReturn(Optional.of(new AccountSession(1L, null, NOW.minusSeconds(12 * 3600))));
        assertThat(service.get(1L).sessionExpired()).isTrue();
    }

    @Test
    void checkReportsNotIntegratedAndDoesNotChangeStatus() {
        Account a = account(SessionStatus.CLOSED);
        when(accounts.findById(1L)).thenReturn(Optional.of(a));
        AccountDtos.CheckResult r = service.check(1L);
        assertThat(r.result()).isEqualTo("NOT_INTEGRATED");
        assertThat(a.getConnectionStatus()).isEqualTo(ConnectionStatus.UNKNOWN);
    }

    @Test
    void updateRejectsStaleVersion() {
        Account a = account(SessionStatus.CLOSED);
        when(accounts.findById(1L)).thenReturn(Optional.of(a));
        assertThatThrownBy(() -> service.update(1L, new AccountDtos.UpdateAccount("B", null, null, null, null, 5)))
                .isInstanceOf(BusinessException.class);
    }

    private static Account account(SessionStatus s) {
        Account a = withId(new Account("Trang", Platform.FACEBOOK), 1L);
        a.setSessionStatus(s);
        return a;
    }

    private static Account withId(Account a, Long id) {
        try {
            Field f = Account.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(a, id);
            return a;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
