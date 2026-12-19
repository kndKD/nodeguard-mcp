package com.kndkd.nodeguardmcp;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/telemetry")
public class TelemetryController {

    private final AuditLedgerService ledgerService;

    // Constructor Dependency Injection (Spring Boot auto-injects AuditLedgerService)
    public TelemetryController(AuditLedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping
    public AuditEntry ingest(@RequestBody TelemetryRequest req) {
        return ledgerService.recordEvent(req.deviceId(), req.metricType(), req.value());
    }

    @GetMapping
    public List<AuditEntry> getLedger() {
        return ledgerService.getAllEntries();
    }

    @GetMapping("/verify")
    public Map<String, Object> verify() {
        return Map.of(
            "chainValid", ledgerService.verifyChain(),
            "totalEntries", ledgerService.getAllEntries().size()
        );
    }

    public record TelemetryRequest(String deviceId, String metricType, String value) {}
}
