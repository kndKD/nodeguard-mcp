package com.kndkd.nodeguardmcp;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AuditLedgerRepository extends JpaRepository<AuditEntryEntity, Long> {
    List<AuditEntryEntity> findAllByOrderByIdAsc();
    Optional<AuditEntryEntity> findTopByOrderByIdDesc();
}
