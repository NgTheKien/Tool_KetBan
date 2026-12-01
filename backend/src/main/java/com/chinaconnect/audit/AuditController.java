package com.chinaconnect.audit;

import com.chinaconnect.common.PageResponse;
import com.chinaconnect.common.Pages;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Set;

@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {
    private final AuditLogRepository repo;

    public AuditController(AuditLogRepository repo) { this.repo = repo; }

    public record AuditView(Long id, String username, String action, String entity, String entityId, String detail, Instant createdAt) {}

    @GetMapping
    public PageResponse<AuditView> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(repo.findAllBy(Pages.of(page, size, null, Set.of(), "createdAt")),
                a -> new AuditView(a.getId(), a.getUsername(), a.getAction(), a.getEntity(), a.getEntityId(), a.getDetail(), a.getCreatedAt()));
    }
}
