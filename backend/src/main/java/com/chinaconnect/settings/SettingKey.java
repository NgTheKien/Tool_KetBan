package com.chinaconnect.settings;

/** Các cài đặt được phép sửa, kèm kiểu và giới hạn giá trị. Khoá lạ bị từ chối. */
public enum SettingKey {
    SYSTEM_PAUSED("system.paused", Type.BOOL, 0, 0, "false"),
    ACCOUNTS_MAX("accounts.max", Type.INT, 1, 10, "10"),
    SESSIONS_MAX_HOURS("sessions.maxHours", Type.INT, 1, 72, "12"),
    LEADS_RETENTION_MONTHS("leads.retentionMonths", Type.INT, 1, 120, "24"),
    AUDIT_RETENTION_DAYS("audit.retentionDays", Type.INT, 30, 3650, "365"),
    MONITOR_MIN_FREQUENCY_HOURS("monitor.minFrequencyHours", Type.INT, 6, 168, "12");

    public enum Type { BOOL, INT }

    public final String key;
    public final Type type;
    public final int min, max;
    public final String defaultValue;

    SettingKey(String key, Type type, int min, int max, String defaultValue) {
        this.key = key;
        this.type = type;
        this.min = min;
        this.max = max;
        this.defaultValue = defaultValue;
    }

    public static SettingKey of(String key) {
        for (SettingKey k : values()) if (k.key.equals(key)) return k;
        return null;
    }

    /** Trả về giá trị đã chuẩn hoá, hoặc null nếu không hợp lệ. */
    public String normalize(String raw) {
        if (raw == null) return null;
        String v = raw.trim();
        if (type == Type.BOOL) return "true".equalsIgnoreCase(v) ? "true" : "false".equalsIgnoreCase(v) ? "false" : null;
        try {
            int n = Integer.parseInt(v);
            return n < min || n > max ? null : String.valueOf(n);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
