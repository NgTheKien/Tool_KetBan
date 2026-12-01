package com.chinaconnect.security;

import com.chinaconnect.audit.AuditService;
import com.chinaconnect.common.BusinessException;
import com.chinaconnect.common.NotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    public static final int MIN_PASSWORD = 10;

    private final AppUserRepository repo;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public UserService(AppUserRepository repo, PasswordEncoder encoder, AuditService audit) {
        this.repo = repo;
        this.encoder = encoder;
        this.audit = audit;
    }

    public record UserView(Long id, String username, String displayName, Role role, boolean enabled) {
        static UserView of(AppUser u) { return new UserView(u.getId(), u.getUsername(), u.getDisplayName(), u.getRole(), u.isEnabled()); }
    }

    @Transactional(readOnly = true)
    public UserView me(String username) {
        return UserView.of(repo.findByUsername(username).orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng")));
    }

    @Transactional(readOnly = true)
    public List<UserView> list() {
        return repo.findAll().stream().map(UserView::of).toList();
    }

    @Transactional
    public UserView create(String username, String password, String displayName, Role role) {
        String name = username.trim().toLowerCase();
        if (repo.existsByUsername(name)) throw new BusinessException("USERNAME_TAKEN", "Tên đăng nhập đã tồn tại");
        checkPassword(password);
        AppUser u = repo.save(new AppUser(name, encoder.encode(password), displayName.trim(), role));
        audit.record("CREATE", "user", u.getId(), "username=" + name + ", role=" + role);
        return UserView.of(u);
    }

    @Transactional
    public UserView update(Long id, String displayName, Role role, Boolean enabled, String actor) {
        AppUser u = repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng"));
        boolean losingAdmin = u.getRole() == Role.ADMIN && u.isEnabled()
                && ((role != null && role != Role.ADMIN) || Boolean.FALSE.equals(enabled));
        if (losingAdmin && repo.countByRoleAndEnabledTrue(Role.ADMIN) <= 1)
            throw new BusinessException("LAST_ADMIN", "Phải còn ít nhất một quản trị viên đang hoạt động");
        if (Boolean.FALSE.equals(enabled) && u.getUsername().equals(actor))
            throw new BusinessException("SELF_DISABLE", "Không thể tự khoá tài khoản đang đăng nhập");
        if (displayName != null && !displayName.isBlank()) u.setDisplayName(displayName.trim());
        if (role != null) u.setRole(role);
        if (enabled != null) u.setEnabled(enabled);
        audit.record("UPDATE", "user", id, "role=" + u.getRole() + ", enabled=" + u.isEnabled());
        return UserView.of(u);
    }

    @Transactional
    public void changePassword(String username, String current, String next) {
        AppUser u = repo.findByUsername(username).orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng"));
        if (!encoder.matches(current, u.getPasswordHash())) throw new BusinessException("BAD_PASSWORD", "Mật khẩu hiện tại không đúng");
        checkPassword(next);
        u.setPasswordHash(encoder.encode(next));
        audit.record("CHANGE_PASSWORD", "user", u.getId(), null);
    }

    static void checkPassword(String p) {
        if (p == null || p.length() < MIN_PASSWORD)
            throw new BusinessException("WEAK_PASSWORD", "Mật khẩu cần ít nhất " + MIN_PASSWORD + " ký tự");
    }
}
