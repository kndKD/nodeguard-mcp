package com.kndkd.nodeguardmcp;

import java.time.Instant;

public record TelemetryEvent(
    String deviceId,      // e.g., "CCTV-SITE-A-01" or "UPS-SERVER-ROOM"
    String metricType,    // e.g., "TEMPERATURE", "TAMPER_ALERT", "PACKET_LOSS"
    String value,         // e.g., "42.5C", "DOOR_OPENED", "15%"
    Instant timestamp
) {}
