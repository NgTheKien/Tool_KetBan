package com.chinaconnect.settings;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    private final SettingsService settings;

    public SettingsController(SettingsService settings) { this.settings = settings; }

    @GetMapping
    public Map<String, String> all() { return settings.all(); }

    @PatchMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> update(@RequestBody Map<String, String> changes, Authentication auth) {
        return settings.update(changes, auth.getName());
    }

    /** Tạm dừng / tiếp tục toàn hệ thống. Thành viên cũng được tạm dừng (an toàn), chỉ quản trị mới được tiếp tục. */
    @PostMapping("/pause")
    public Map<String, String> pause(Authentication auth) {
        return settings.update(Map.of(SettingKey.SYSTEM_PAUSED.key, "true"), auth.getName());
    }

    @PostMapping("/resume")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> resume(Authentication auth) {
        return settings.update(Map.of(SettingKey.SYSTEM_PAUSED.key, "false"), auth.getName());
    }
}
