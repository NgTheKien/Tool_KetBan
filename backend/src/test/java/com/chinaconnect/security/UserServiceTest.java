package com.chinaconnect.security;

import com.chinaconnect.audit.AuditService;
import com.chinaconnect.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class UserServiceTest {
    AppUserRepository repo = mock(AppUserRepository.class);
    UserService service = new UserService(repo, new BCryptPasswordEncoder(4), mock(AuditService.class));

    @Test
    void rejectsShortPassword() {
        assertThatThrownBy(() -> service.create("lan", "short", "Lan", Role.MEMBER))
                .isInstanceOf(BusinessException.class).hasMessageContaining("10");
    }

    @Test
    void cannotDemoteLastAdmin() {
        AppUser admin = new AppUser("admin", "x", "Admin", Role.ADMIN);
        when(repo.findById(1L)).thenReturn(Optional.of(admin));
        when(repo.countByRoleAndEnabledTrue(Role.ADMIN)).thenReturn(1L);
        assertThatThrownBy(() -> service.update(1L, null, Role.MEMBER, null, "other"))
                .isInstanceOf(BusinessException.class).hasMessageContaining("quản trị");
    }

    @Test
    void cannotDisableSelf() {
        AppUser u = new AppUser("lan", "x", "Lan", Role.MEMBER);
        when(repo.findById(2L)).thenReturn(Optional.of(u));
        assertThatThrownBy(() -> service.update(2L, null, null, false, "lan")).isInstanceOf(BusinessException.class);
    }
}
