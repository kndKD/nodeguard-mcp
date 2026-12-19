package com.kndkd.nodeguardmcp;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_ledger")
public class AuditEntryEntity {

    @Id
    private Long id; // block index (0, 1, 2...)

    @Column(nullable = false)
    private String previousHash;

    @Column(nullable = false)
    private String deviceId;

    @Column(nullable = false)
    private String metricType;

    @Column(nullable = false)
    private String value;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private String currentHash;

    protected AuditEntryEntity() {}

    public AuditEntryEntity(Long id, String previousHash, String deviceId, String metricType, String value, Instant timestamp, String currentHash) {
        this.id = id;
        this.previousHash = previousHash;
        this.deviceId = deviceId;
        this.metricType = metricType;
        this.value = value;
        this.timestamp = timestamp;
        this.currentHash = currentHash;
    }

    public AuditEntry toRecord() {
        return new AuditEntry(id, previousHash, new TelemetryEvent(deviceId, metricType, value, timestamp), currentHash);
    }
}
