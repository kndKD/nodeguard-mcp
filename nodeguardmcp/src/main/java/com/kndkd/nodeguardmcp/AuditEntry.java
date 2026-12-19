package com.kndkd.nodeguardmcp;

public record AuditEntry(
    long index,
    String previousHash,
    TelemetryEvent event,
    String currentHash
) {}
