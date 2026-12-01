package com.chinaconnect.settings;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "application_settings")
public class ApplicationSetting {
    @Id @Column(name = "setting_key") private String key;
    @Column(name = "setting_value", nullable = false) private String value;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "updated_by") private String updatedBy;

    protected ApplicationSetting() {}

    public ApplicationSetting(String key, String value, String updatedBy) {
        this.key = key;
        set(value, updatedBy);
    }

    public void set(String value, String updatedBy) {
        this.value = value;
        this.updatedBy = updatedBy;
        this.updatedAt = Instant.now();
    }

    public String getKey() { return key; }
    public String getValue() { return value; }
    public Instant getUpdatedAt() { return updatedAt; }
    public String getUpdatedBy() { return updatedBy; }
}
