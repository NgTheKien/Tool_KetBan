package com.chinaconnect.account;

import com.chinaconnect.account.AccountDtos.*;
import com.chinaconnect.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) { this.service = service; }

    @GetMapping
    public PageResponse<AccountView> list(@RequestParam(required = false) String q,
                                          @RequestParam(required = false) Platform platform,
                                          @RequestParam(required = false) SessionStatus session,
                                          @RequestParam(required = false) ConnectionStatus connection,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size,
                                          @RequestParam(required = false) String sort) {
        return service.search(q, platform, session, connection, page, size, sort);
    }

    @GetMapping("/{id}")
    public AccountView get(@PathVariable Long id) { return service.get(id); }

    @PostMapping
    public ResponseEntity<AccountView> create(@Valid @RequestBody CreateAccount body, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(body, auth.getName()));
    }

    @PatchMapping("/{id}")
    public AccountView update(@PathVariable Long id, @Valid @RequestBody UpdateAccount body) { return service.update(id, body); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/session/open")
    public AccountView open(@PathVariable Long id, Authentication auth) { return service.openSession(id, auth.getName()); }

    @PostMapping("/{id}/session/close")
    public AccountView close(@PathVariable Long id) { return service.closeSession(id, "MANUAL"); }

    @PostMapping("/{id}/session/pause")
    public AccountView pause(@PathVariable Long id) { return service.pause(id); }

    @PostMapping("/{id}/session/resume")
    public AccountView resume(@PathVariable Long id) { return service.resume(id); }

    @PostMapping("/{id}/check")
    public CheckResult check(@PathVariable Long id) { return service.check(id); }

    @GetMapping("/{id}/sessions")
    public List<SessionView> history(@PathVariable Long id) { return service.history(id); }
}
