package com.chinaconnect.notification;

import com.chinaconnect.common.NotFoundException;
import com.chinaconnect.common.PageResponse;
import com.chinaconnect.common.Pages;
import com.chinaconnect.security.AppUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository repo;
    private final AppUserRepository users;

    public NotificationController(NotificationRepository repo, AppUserRepository users) {
        this.repo = repo;
        this.users = users;
    }

    public record NotificationView(Long id, Notification.Level level, String title, String body, String link, Instant readAt, Instant createdAt) {}

    @GetMapping
    @Transactional(readOnly = true)
    public PageResponse<NotificationView> list(Authentication auth, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(repo.forUser(uid(auth), Pages.of(page, size, null, Set.of(), "createdAt")),
                n -> new NotificationView(n.getId(), n.getLevel(), n.getTitle(), n.getBody(), n.getLink(), n.getReadAt(), n.getCreatedAt()));
    }

    @PostMapping("/{id}/read")
    @Transactional
    public ResponseEntity<Void> read(@PathVariable Long id, Authentication auth) {
        Notification n = repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy thông báo"));
        if (n.getUserId() != null && !Objects.equals(n.getUserId(), uid(auth))) throw new NotFoundException("Không tìm thấy thông báo");
        n.markRead();
        return ResponseEntity.noContent().build();
    }

    private Long uid(Authentication auth) {
        return users.findByUsername(auth.getName()).map(u -> u.getId()).orElse(-1L);
    }
}
