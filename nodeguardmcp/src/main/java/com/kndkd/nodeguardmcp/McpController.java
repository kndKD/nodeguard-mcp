package com.kndkd.nodeguardmcp;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/mcp")
public class McpController {

    private final AuditLedgerService ledgerService;

    public McpController(AuditLedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    // 1. AI agents walata ape server eke thiyena tools list eka pennanawa
    @GetMapping("/tools")
    public Map<String, Object> listTools() {
        return Map.of(
            "server", "NodeGuard-MCP",
            "protocolVersion", "2024-11-05",
            "tools", List.of(
                Map.of(
                    "name", "verify_chain_integrity",
                    "description", "Verifies the SHA-256 hash chain integrity of the NodeGuard audit ledger."
                ),
                Map.of(
                    "name", "get_recent_alerts",
                    "description", "Returns the most recent IoT/Edge telemetry alerts from the ledger.",
                    "parameters", Map.of("limit", "integer (default 5)")
                ),
                Map.of(
                    "name", "get_device_history",
                    "description", "Filters audit ledger entries for a specific deviceId.",
                    "parameters", Map.of("deviceId", "string (e.g., NVR-SERVER-ROOM)")
                )
            )
        );
    }

    // 2. AI agent eka tool ekak call karaddi execute wena endpoint eka
    @PostMapping("/call")
    public Map<String, Object> callTool(@RequestBody McpToolCallRequest req) {
        return switch (req.tool()) {
            case "verify_chain_integrity" -> Map.of(
                "tool", req.tool(),
                "result", Map.of(
                    "chainValid", ledgerService.verifyChain(),
                    "totalEntries", ledgerService.getAllEntries().size()
                )
            );
            case "get_recent_alerts" -> {
                int limit = (req.args() != null && req.args().get("limit") instanceof Number n) ? n.intValue() : 5;
                List<AuditEntry> all = ledgerService.getAllEntries();
                int from = Math.max(0, all.size() - limit);
                yield Map.of(
                    "tool", req.tool(),
                    "result", all.subList(from, all.size())
                );
            }
            case "get_device_history" -> {
                String deviceId = (req.args() != null) ? String.valueOf(req.args().getOrDefault("deviceId", "")) : "";
                List<AuditEntry> filtered = ledgerService.getAllEntries().stream()
                    .filter(e -> e.event().deviceId().equalsIgnoreCase(deviceId))
                    .toList();
                yield Map.of(
                    "tool", req.tool(),
                    "deviceId", deviceId,
                    "result", filtered
                );
            }
            default -> Map.of("error", "Unknown MCP tool: " + req.tool());
        };
    }

    public record McpToolCallRequest(String tool, Map<String, Object> args) {}
}
