package com.kndkd.nodeguardmcp;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class McpSecurityFilter implements Filter {

    private static final String API_KEY_HEADER = "X-API-Key";

    @Value("${nodeguard.mcp.api-key}")
    private String expectedApiKey;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Protect only MCP tool execution endpoint
        if ("/api/v1/mcp/call".equals(req.getRequestURI())) {
            String providedKey = req.getHeader(API_KEY_HEADER);

            if (providedKey == null || !constantTimeEquals(expectedApiKey, providedKey)) {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.setContentType("application/json");
                res.getWriter().write("{\"error\":\"Unauthorized: missing or invalid X-API-Key header\"}");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    // Timing-attack safe comparison
    private boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
            a.getBytes(StandardCharsets.UTF_8),
            b.getBytes(StandardCharsets.UTF_8)
        );
    }
}
