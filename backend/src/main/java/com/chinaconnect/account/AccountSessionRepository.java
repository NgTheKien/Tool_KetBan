package com.chinaconnect.account;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountSessionRepository extends JpaRepository<AccountSession, Long> {
    Optional<AccountSession> findFirstByAccountIdAndEndedAtIsNullOrderByStartedAtDesc(Long accountId);
    List<AccountSession> findByAccountIdOrderByStartedAtDesc(Long accountId, Pageable pageable);
}
