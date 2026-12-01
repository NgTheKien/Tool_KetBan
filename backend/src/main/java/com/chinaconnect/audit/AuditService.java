package com.chinaconnect.audit;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Ghi nhật ký thay đổi dữ liệu quan trọng. Không bao giờ ghi mật khẩu hay token. */
@Service
public class AuditService {
    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) { this.repo = repo; }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String action, String entity, Object entityId, String detail) {
        repo.save(new AuditLog(currentUsername(), action, entity, entityId == null ? null : String.valueOf(entityId), detail));
    }

    public static String currentUsername() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null || !a.isAuthenticated() ? null : a.getName();
    }
}
