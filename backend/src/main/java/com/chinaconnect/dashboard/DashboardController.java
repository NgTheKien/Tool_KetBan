package com.chinaconnect.dashboard;

import com.chinaconnect.account.AccountRepository;
import com.chinaconnect.account.SessionStatus;
import com.chinaconnect.notification.NotificationRepository;
import com.chinaconnect.security.AppUserRepository;
import com.chinaconnect.settings.SettingsService;
import jakarta.persistence.EntityManager;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;

/**
 * Số liệu Dashboard — đếm trực tiếp từ cơ sở dữ liệu. Module chưa triển khai trả về null (không phải 0 giả).
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final AccountRepository accounts;
    private final NotificationRepository notifications;
    private final AppUserRepository users;
    private final SettingsService settings;
    private final EntityManager em;

    public DashboardController(AccountRepository accounts, NotificationRepository notifications, AppUserRepository users,
                               SettingsService settings, EntityManager em) {
        this.accounts = accounts;
        this.notifications = notifications;
        this.users = users;
        this.settings = settings;
        this.em = em;
    }

    public record Resources(long heapUsedMb, long heapMaxMb, Double processCpuPercent, int threads) {}

    public record Summary(boolean systemPaused, long accounts, long openSessions, long pausedSessions, long accountsNeedingAttention,
                          long communities, Long relevantCommunities, Long newCommunities7d,
                          Long leads, Long leadsPendingVerification, long unreadNotifications, Resources resources) {}

    @GetMapping("/summary")
    @Transactional(readOnly = true)
    public Summary summary(Authentication auth) {
        Long uid = users.findByUsername(auth.getName()).map(u -> u.getId()).orElse(-1L);
        long communities = count("select count(*) from communities");
        return new Summary(
                settings.isSystemPaused(),
                accounts.count(),
                accounts.countBySessionStatus(SessionStatus.OPEN),
                accounts.countBySessionStatus(SessionStatus.PAUSED),
                accounts.countNeedingAttention(),
                communities,
                null, null,   // Phase 2: chấm điểm & phát hiện cộng đồng
                null, null,   // Phase 4: người quan tâm
                notifications.unreadForUser(uid),
                resources());
    }

    private long count(String sql) {
        return ((Number) em.createNativeQuery(sql).getSingleResult()).longValue();
    }

    /** Tài nguyên của chính tiến trình backend (JVM). CPU có thể không có trên một số hệ điều hành → null. */
    static Resources resources() {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long max = rt.maxMemory() / (1024 * 1024);
        Double cpu = null;
        if (ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os) {
            double load = os.getProcessCpuLoad();
            if (load >= 0) cpu = Math.round(load * 1000) / 10.0;
        }
        return new Resources(used, max, cpu, ManagementFactory.getThreadMXBean().getThreadCount());
    }
}
