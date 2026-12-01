package com.chinaconnect.account;

import com.chinaconnect.account.AccountDtos.*;
import com.chinaconnect.audit.AuditService;
import com.chinaconnect.common.BusinessException;
import com.chinaconnect.common.NotFoundException;
import com.chinaconnect.common.PageResponse;
import com.chinaconnect.common.Pages;
import com.chinaconnect.security.AppUserRepository;
import com.chinaconnect.settings.SettingKey;
import com.chinaconnect.settings.SettingsService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Quản lý hồ sơ tài khoản và phiên làm việc. Không lưu mật khẩu, cookie, token.
 * Mở phiên = người vận hành xác nhận đang làm việc với tài khoản này trong hồ sơ trình duyệt riêng của nó.
 * Phiên hết hạn được tính khi đọc (không có tác vụ nền chạy định kỳ).
 */
@Service
public class AccountService {
    private static final Set<String> SORTABLE = Set.of("displayName", "platform", "connectionStatus", "sessionStatus", "lastActiveAt", "createdAt");

    private final AccountRepository accounts;
    private final AccountSessionRepository sessions;
    private final AppUserRepository users;
    private final SettingsService settings;
    private final AuditService audit;
    private final List<PlatformSessionAdapter> adapters;
    private final Clock clock;

    public AccountService(AccountRepository accounts, AccountSessionRepository sessions, AppUserRepository users,
                          SettingsService settings, AuditService audit, List<PlatformSessionAdapter> adapters, Clock clock) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.users = users;
        this.settings = settings;
        this.audit = audit;
        this.adapters = adapters;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<AccountView> search(String q, Platform platform, SessionStatus session, ConnectionStatus connection,
                                            int page, int size, String sort) {
        String query = q == null ? "" : q.trim(); // chuỗi rỗng = không lọc (tránh tham số null trong LIKE)
        return PageResponse.of(accounts.search(query, platform, session, connection, Pages.of(page, size, sort, SORTABLE, "createdAt")), this::view);
    }

    @Transactional(readOnly = true)
    public AccountView get(Long id) { return view(find(id)); }

    @Transactional
    public AccountView create(CreateAccount in, String actor) {
        int max = settings.getInt(SettingKey.ACCOUNTS_MAX);
        if (accounts.count() >= max)
            throw new BusinessException("ACCOUNT_LIMIT", "Đã đạt giới hạn " + max + " tài khoản. Tăng giới hạn trong Cài đặt nếu cần.");
        String name = in.displayName().trim();
        if (accounts.existsByPlatformAndDisplayNameIgnoreCase(in.platform(), name))
            throw new BusinessException("DUPLICATE", "Đã có tài khoản cùng tên trên nền tảng này");
        Account a = new Account(name, in.platform());
        a.setBrowserProfile(blankToNull(in.browserProfile()));
        a.setNote(blankToNull(in.note()));
        users.findByUsername(actor).ifPresent(u -> a.setOwnerUserId(u.getId()));
        accounts.save(a);
        audit.record("CREATE", "account", a.getId(), "platform=" + a.getPlatform() + ", name=" + name);
        return view(a);
    }

    @Transactional
    public AccountView update(Long id, UpdateAccount in) {
        Account a = find(id);
        if (in.version() != a.getVersion())
            throw new BusinessException("STALE", "Tài khoản vừa được người khác sửa. Hãy tải lại rồi thử lại.");
        Platform platform = in.platform() != null ? in.platform() : a.getPlatform();
        String name = in.displayName() != null && !in.displayName().isBlank() ? in.displayName().trim() : a.getDisplayName();
        if (accounts.existsByPlatformAndDisplayNameIgnoreCaseAndIdNot(platform, name, id))
            throw new BusinessException("DUPLICATE", "Đã có tài khoản cùng tên trên nền tảng này");
        a.setDisplayName(name);
        a.setPlatform(platform);
        if (in.browserProfile() != null) a.setBrowserProfile(blankToNull(in.browserProfile()));
        if (in.note() != null) a.setNote(blankToNull(in.note()));
        if (in.connectionStatus() != null) a.setConnectionStatus(in.connectionStatus());
        audit.record("UPDATE", "account", id, "connection=" + a.getConnectionStatus());
        return view(a);
    }

    /** Xoá khỏi hệ thống quản lý (không đụng tới tài khoản thật trên nền tảng). Lịch sử phiên bị xoá theo. */
    @Transactional
    public void delete(Long id) {
        Account a = find(id);
        accounts.delete(a);
        audit.record("DELETE", "account", id, "name=" + a.getDisplayName());
    }

    @Transactional
    public AccountView openSession(Long id, String actor) {
        if (settings.isSystemPaused())
            throw new BusinessException("SYSTEM_PAUSED", "Hệ thống đang tạm dừng. Quản trị viên cần bấm Tiếp tục trước.");
        Account a = find(id);
        if (a.getConnectionStatus() == ConnectionStatus.NEEDS_VERIFICATION)
            throw new BusinessException("NEEDS_VERIFICATION", "Tài khoản đang cần xác minh. Hãy xử lý trên nền tảng rồi cập nhật trạng thái trước.");
        Instant now = clock.instant();
        sessions.findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(id).ifPresent(s -> s.end(now, "REOPENED"));
        Long uid = users.findByUsername(actor).map(u -> u.getId()).orElse(null);
        sessions.save(new AccountSession(id, uid, now));
        a.setSessionStatus(SessionStatus.OPEN);
        a.setPaused(false);
        a.setLastActiveAt(now);
        audit.record("OPEN_SESSION", "account", id, null);
        return view(a);
    }

    @Transactional
    public AccountView closeSession(Long id, String reason) {
        Account a = find(id);
        sessions.findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(id).ifPresent(s -> s.end(clock.instant(), reason));
        a.setSessionStatus(SessionStatus.CLOSED);
        a.setPaused(false);
        audit.record("CLOSE_SESSION", "account", id, reason);
        return view(a);
    }

    @Transactional
    public AccountView pause(Long id) {
        Account a = find(id);
        if (a.getSessionStatus() != SessionStatus.OPEN)
            throw new BusinessException("NOT_OPEN", "Chỉ tạm dừng được phiên đang mở");
        a.setSessionStatus(SessionStatus.PAUSED);
        a.setPaused(true);
        audit.record("PAUSE_SESSION", "account", id, null);
        return view(a);
    }

    /** Khôi phục phiên đang tạm dừng — chỉ khi phiên chưa hết hạn và tài khoản không cần xác minh. */
    @Transactional(noRollbackFor = BusinessException.class) // phiên hết hạn vẫn được đóng dù báo lỗi
    public AccountView resume(Long id) {
        if (settings.isSystemPaused())
            throw new BusinessException("SYSTEM_PAUSED", "Hệ thống đang tạm dừng. Quản trị viên cần bấm Tiếp tục trước.");
        Account a = find(id);
        if (a.getSessionStatus() != SessionStatus.PAUSED)
            throw new BusinessException("NOT_PAUSED", "Phiên không ở trạng thái tạm dừng");
        if (a.getConnectionStatus() == ConnectionStatus.NEEDS_VERIFICATION)
            throw new BusinessException("NEEDS_VERIFICATION", "Tài khoản đang cần xác minh");
        if (isExpired(a)) {
            closeSession(id, "EXPIRED");
            throw new BusinessException("SESSION_EXPIRED", "Phiên đã quá thời gian cho phép. Hãy mở phiên mới.");
        }
        a.setSessionStatus(SessionStatus.OPEN);
        a.setPaused(false);
        a.setLastActiveAt(clock.instant());
        audit.record("RESUME_SESSION", "account", id, null);
        return view(a);
    }

    @Transactional
    public CheckResult check(Long id) {
        Account a = find(id);
        PlatformSessionAdapter.Result r = adapters.stream().filter(x -> x.supports(a.getPlatform())).findFirst()
                .map(x -> x.check(a)).orElse(PlatformSessionAdapter.Result.NOT_INTEGRATED);
        if (r == PlatformSessionAdapter.Result.NOT_INTEGRATED)
            return new CheckResult(r.name(), "Chưa tích hợp kiểm tra tự động với " + a.getPlatform()
                    + ". Hãy mở hồ sơ trình duyệt \"" + (a.getBrowserProfile() == null ? "?" : a.getBrowserProfile())
                    + "\", tự kiểm tra rồi cập nhật trạng thái kết nối.", view(a));
        a.setConnectionStatus(ConnectionStatus.valueOf(r.name()));
        audit.record("CHECK", "account", id, "result=" + r);
        return new CheckResult(r.name(), "Đã cập nhật trạng thái kết nối.", view(a));
    }

    @Transactional(readOnly = true)
    public List<SessionView> history(Long id) {
        find(id);
        return sessions.findByAccountIdOrderByStartedAtDesc(id, PageRequest.of(0, 20)).stream()
                .map(s -> new SessionView(s.getId(), s.getStartedAt(), s.getEndedAt(), s.getEndReason())).toList();
    }

    boolean isExpired(Account a) {
        if (a.getSessionStatus() == SessionStatus.CLOSED) return false;
        Instant started = sessions.findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(a.getId())
                .map(AccountSession::getStartedAt).orElse(null);
        if (started == null) return false;
        return Duration.between(started, clock.instant()).toHours() >= settings.getInt(SettingKey.SESSIONS_MAX_HOURS);
    }

    private AccountView view(Account a) {
        Instant started = a.getSessionStatus() == SessionStatus.CLOSED ? null
                : sessions.findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(a.getId()).map(AccountSession::getStartedAt).orElse(null);
        boolean expired = started != null
                && Duration.between(started, clock.instant()).toHours() >= settings.getInt(SettingKey.SESSIONS_MAX_HOURS);
        return new AccountView(a.getId(), a.getDisplayName(), a.getPlatform(), a.getBrowserProfile(), a.getNote(),
                a.getConnectionStatus(), a.getSessionStatus(), expired, a.isNeedsVerification(), a.isPaused(),
                a.getLastActiveAt(), started, a.getCreatedAt(), a.getUpdatedAt(), a.getVersion());
    }

    private Account find(Long id) {
        return accounts.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản #" + id));
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
