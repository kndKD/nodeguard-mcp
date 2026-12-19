package com.kndkd.nodeguardmcp;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class StatusController {

    @GetMapping("/status")
    public Map<String, Object> getSystemStatus() {
        return Map.of(
            "service", "NodeGuard-MCP",
            "status", "ONLINE",
            "mode", "Zero-Trust Control Plane",
            "timestamp", Instant.now().toString()
        );
    }
}
