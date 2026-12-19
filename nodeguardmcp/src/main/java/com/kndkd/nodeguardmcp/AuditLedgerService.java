package com.kndkd.nodeguardmcp;

import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;

@Service
public class AuditLedgerService {

    private final AuditLedgerRepository repository;

    public AuditLedgerService(AuditLedgerRepository repository) {
        this.repository = repository;
    }

    public synchronized AuditEntry recordEvent(String deviceId, String metricType, String value) {
        var lastOpt = repository.findTopByOrderByIdDesc();
        long index = lastOpt.map(e -> e.toRecord().index() + 1).orElse(0L);
        String previousHash = lastOpt.map(e -> e.toRecord().currentHash()).orElse("GENESIS");
        Instant timestamp = Instant.now().truncatedTo(ChronoUnit.MILLIS);

        String payload = index + "|" + previousHash + "|" + deviceId + "|" + metricType + "|" + value + "|" + timestamp;
        String currentHash = sha256(payload);

        AuditEntryEntity saved = repository.save(
            new AuditEntryEntity(index, previousHash, deviceId, metricType, value, timestamp, currentHash)
        );
        return saved.toRecord();
    }

    public List<AuditEntry> getAllEntries() {
        return repository.findAllByOrderByIdAsc().stream()
                .map(AuditEntryEntity::toRecord)
                .toList();
    }

    public boolean verifyChain() {
        List<AuditEntry> entries = getAllEntries();
        for (int i = 0; i < entries.size(); i++) {
            AuditEntry current = entries.get(i);
            String expectedPrevHash = (i == 0) ? "GENESIS" : entries.get(i - 1).currentHash();

            if (!current.previousHash().equals(expectedPrevHash)) {
                return false;
            }

            TelemetryEvent e = current.event();
            String payload = current.index() + "|" + current.previousHash() + "|" + e.deviceId() + "|" + e.metricType() + "|" + e.value() + "|" + e.timestamp();
            if (!current.currentHash().equals(sha256(payload))) {
                return false;
            }
        }
        return true;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
