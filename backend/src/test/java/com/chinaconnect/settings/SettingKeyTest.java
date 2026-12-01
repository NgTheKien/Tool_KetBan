package com.chinaconnect.settings;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SettingKeyTest {
    @Test
    void boolNormalizes() {
        assertThat(SettingKey.SYSTEM_PAUSED.normalize(" TRUE ")).isEqualTo("true");
        assertThat(SettingKey.SYSTEM_PAUSED.normalize("yes")).isNull();
    }

    @Test
    void intRespectsRange() {
        assertThat(SettingKey.ACCOUNTS_MAX.normalize("10")).isEqualTo("10");
        assertThat(SettingKey.ACCOUNTS_MAX.normalize("11")).isNull();
        assertThat(SettingKey.ACCOUNTS_MAX.normalize("0")).isNull();
        assertThat(SettingKey.ACCOUNTS_MAX.normalize("abc")).isNull();
    }

    @Test
    void unknownKeyIsNull() {
        assertThat(SettingKey.of("does.not.exist")).isNull();
        assertThat(SettingKey.of("sessions.maxHours")).isEqualTo(SettingKey.SESSIONS_MAX_HOURS);
    }
}
