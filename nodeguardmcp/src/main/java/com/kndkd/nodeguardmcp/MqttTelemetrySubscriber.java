package com.kndkd.nodeguardmcp;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Component
public class MqttTelemetrySubscriber {

    private static final String BROKER_URL = "tcp://localhost:1883";
    private static final String TOPIC = "nodeguard/telemetry/+";

    private final AuditLedgerService ledgerService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MqttClient client;

    public MqttTelemetrySubscriber(AuditLedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostConstruct
    public void connect() {
        try {
            client = new MqttClient(BROKER_URL, "nodeguard-backend-" + System.currentTimeMillis(), new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);

            client.connect(options);
            client.subscribe(TOPIC, (topic, message) -> {
                String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
                handleIncomingMessage(topic, payload);
            });

            System.out.println("✅ MQTT Connected to " + BROKER_URL + " | Subscribed to: " + TOPIC);
        } catch (MqttException e) {
            System.err.println("❌ MQTT Connection failed: " + e.getMessage());
        }
    }

    private void handleIncomingMessage(String topic, String payload) {
        try {
            JsonNode json = objectMapper.readTree(payload);
            String deviceId = json.path("deviceId").asText("UNKNOWN-DEVICE");
            String metricType = json.path("metricType").asText("UNKNOWN");
            String value = json.path("value").asText("");

            AuditEntry entry = ledgerService.recordEvent(deviceId, metricType, value);
            System.out.println("📥 MQTT -> Ledger #" + entry.index() + " [" + deviceId + "] " + metricType + "=" + value);
        } catch (Exception e) {
            System.err.println("⚠️ Invalid MQTT payload on " + topic + ": " + payload);
        }
    }

    @PreDestroy
    public void disconnect() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
                client.close();
            }
        } catch (MqttException ignored) {}
    }
}
