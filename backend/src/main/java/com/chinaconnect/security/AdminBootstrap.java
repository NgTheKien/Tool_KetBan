package com.chinaconnect.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Tạo quản trị viên đầu tiên từ biến môi trường khi chưa có người dùng nào. Không ghi mật khẩu ra log. */
@Component
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final AppUserRepository repo;
    private final PasswordEncoder encoder;
    private final String username, password, displayName;

    public AdminBootstrap(AppUserRepository repo, PasswordEncoder encoder,
                          @Value("${app.bootstrap-admin.username:}") String username,
                          @Value("${app.bootstrap-admin.password:}") String password,
                          @Value("${app.bootstrap-admin.display-name:Quản trị}") String displayName) {
        this.repo = repo;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
        this.displayName = displayName;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (repo.count() > 0) return;
        if (username.isBlank() || password.length() < UserService.MIN_PASSWORD) {
            log.warn("Chưa có người dùng nào. Đặt APP_ADMIN_USERNAME và APP_ADMIN_PASSWORD (≥ {} ký tự) rồi khởi động lại.", UserService.MIN_PASSWORD);
            return;
        }
        repo.save(new AppUser(username.trim().toLowerCase(), encoder.encode(password), displayName, Role.ADMIN));
        log.info("Đã tạo quản trị viên đầu tiên: {}", username.trim().toLowerCase());
    }
}
