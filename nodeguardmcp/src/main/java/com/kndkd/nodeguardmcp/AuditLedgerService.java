package com.kndkd.nodeguardmcp;

import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
public class AuditLedgerService {

    private final List<AuditEntry> ledger = new ArrayList<>();

    public synchronized AuditEntry recordEvent(String deviceId, String metricType, String value) {
        long index = ledger.size();
        String previousHash = ledger.isEmpty() ? "GENESIS" : ledger.get(ledger.size() - 1).currentHash();
        TelemetryEvent event = new TelemetryEvent(deviceId, metricType, value, Instant.now());

        String payload = index + "|" + previousHash + "|" + deviceId + "|" + metricType + "|" + value + "|" + event.timestamp();
        String currentHash = sha256(payload);

        AuditEntry entry = new AuditEntry(index, previousHash, event, currentHash);
        ledger.add(entry);
        return entry;
    }

    public List<AuditEntry> getAllEntries() {
        return List.copyOf(ledger);
    }

    public boolean verifyChain() {
        for (int i = 0; i < ledger.size(); i++) {
            AuditEntry current = ledger.get(i);
            String expectedPrevHash = (i == 0) ? "GENESIS" : ledger.get(i - 1).currentHash();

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
