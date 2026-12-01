package com.chinaconnect.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) { this.users = users; }

    public record CreateUser(
            @NotBlank @Size(max = 50) @Pattern(regexp = "[a-zA-Z0-9._-]+", message = "Chỉ dùng chữ không dấu, số, . _ -") String username,
            @NotBlank String password,
            @NotBlank @Size(max = 100) String displayName,
            @NotNull Role role) {}

    public record UpdateUser(@Size(max = 100) String displayName, Role role, Boolean enabled) {}

    public record ChangePassword(@NotBlank String currentPassword, @NotBlank String newPassword) {}

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserService.UserView> list() { return users.list(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserService.UserView create(@Valid @RequestBody CreateUser b) {
        return users.create(b.username(), b.password(), b.displayName(), b.role());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserService.UserView update(@PathVariable Long id, @Valid @RequestBody UpdateUser b, Authentication auth) {
        return users.update(id, b.displayName(), b.role(), b.enabled(), auth.getName());
    }

    @PostMapping("/me/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePassword b, Authentication auth) {
        users.changePassword(auth.getName(), b.currentPassword(), b.newPassword());
        return ResponseEntity.noContent().build();
    }
}
