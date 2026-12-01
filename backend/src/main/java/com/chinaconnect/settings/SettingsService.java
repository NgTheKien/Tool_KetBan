package com.chinaconnect.settings;

import com.chinaconnect.audit.AuditService;
import com.chinaconnect.common.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Cài đặt hệ thống. Bộ đệm nhỏ cố định (chỉ các khoá trong SettingKey), xoá khi có thay đổi. */
@Service
public class SettingsService {
    private final ApplicationSettingRepository repo;
    private final AuditService audit;
    private final Map<SettingKey, String> cache = new ConcurrentHashMap<>();

    public SettingsService(ApplicationSettingRepository repo, AuditService audit) {
        this.repo = repo;
        this.audit = audit;
    }

    public String get(SettingKey k) {
        return cache.computeIfAbsent(k, key -> repo.findById(key.key)
                .map(ApplicationSetting::getValue)
                .map(key::normalize)
                .orElse(key.defaultValue));
    }

    public int getInt(SettingKey k) { return Integer.parseInt(get(k)); }

    public boolean isSystemPaused() { return Boolean.parseBoolean(get(SettingKey.SYSTEM_PAUSED)); }

    public Map<String, String> all() {
        Map<String, String> m = new LinkedHashMap<>();
        for (SettingKey k : SettingKey.values()) m.put(k.key, get(k));
        return m;
    }

    @Transactional
    public Map<String, String> update(Map<String, String> changes, String actor) {
        Map<SettingKey, String> valid = new LinkedHashMap<>();
        for (var e : changes.entrySet()) {
            SettingKey k = SettingKey.of(e.getKey());
            if (k == null) throw new BusinessException("UNKNOWN_SETTING", "Cài đặt không tồn tại: " + e.getKey());
            String v = k.normalize(e.getValue());
            if (v == null) throw new BusinessException("INVALID_SETTING",
                    k.type == SettingKey.Type.BOOL ? k.key + " phải là true/false" : k.key + " phải trong khoảng " + k.min + "–" + k.max);
            valid.put(k, v);
        }
        for (var e : valid.entrySet()) {
            ApplicationSetting s = repo.findById(e.getKey().key).orElse(null);
            if (s == null) repo.save(new ApplicationSetting(e.getKey().key, e.getValue(), actor));
            else s.set(e.getValue(), actor);
            audit.record("UPDATE", "setting", e.getKey().key, "value=" + e.getValue());
        }
        // Xoá bộ đệm sau khi giao dịch ghi thành công
        valid.keySet().forEach(cache::remove);
        return all();
    }

    /** Dùng cho kiểm thử hoặc khi có thay đổi từ ngoài ứng dụng. */
    public void clearCache() { cache.clear(); }
}
