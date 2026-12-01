package com.chinaconnect.account;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AccountRepository extends JpaRepository<Account, Long> {
    boolean existsByPlatformAndDisplayNameIgnoreCase(Platform platform, String displayName);
    boolean existsByPlatformAndDisplayNameIgnoreCaseAndIdNot(Platform platform, String displayName, Long id);

    @Query("""
            select a from Account a
            where (:q = '' or lower(a.displayName) like lower(concat('%', :q, '%'))
                   or lower(coalesce(a.note, '')) like lower(concat('%', :q, '%')))
              and (:platform is null or a.platform = :platform)
              and (:session is null or a.sessionStatus = :session)
              and (:connection is null or a.connectionStatus = :connection)
            """)
    Page<Account> search(String q, Platform platform, SessionStatus session, ConnectionStatus connection, Pageable pageable);

    long countBySessionStatus(SessionStatus s);

    @Query("select count(a) from Account a where a.connectionStatus in (com.chinaconnect.account.ConnectionStatus.NEEDS_LOGIN, com.chinaconnect.account.ConnectionStatus.NEEDS_VERIFICATION)")
    long countNeedingAttention();
}
