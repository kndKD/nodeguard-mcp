import json
import random
import time
from datetime import datetime, timezone
import paho.mqtt.client as mqtt

BROKER_HOST = "localhost"
BROKER_PORT = 1883
TOPIC_PREFIX = "nodeguard/telemetry"

DEVICES = [
    {"id": "CCTV-GATE-01", "site": "site-a", "metric": "TEMPERATURE", "values": ["38.2C", "41.5C", "47.8C", "52.1C"]},
    {"id": "CCTV-GATE-02", "site": "site-a", "metric": "MOTION_TAMPER", "values": ["NORMAL", "LENS_OBSTRUCTED", "CABLE_CUT_DETECTED"]},
    {"id": "NVR-SERVER-ROOM", "site": "hq", "metric": "DISK_HEALTH", "values": ["OK", "DEGRADED", "BAD_SECTOR_WARN"]},
    {"id": "UPS-MAIN-RACK", "site": "hq", "metric": "BATTERY_LEVEL", "values": ["98%", "84%", "62%", "29%"]},
    {"id": "NET-SW-CORE-01", "site": "hq", "metric": "PACKET_LOSS", "values": ["0.0%", "0.4%", "2.1%", "14.5%"]},
]

def main():
    client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2, client_id="nodeguard-edge-sim")
    client.connect(BROKER_HOST, BROKER_PORT, keepalive=60)
    client.loop_start()
    print(f"Edge Simulator started -> publishing to {BROKER_HOST}:{BROKER_PORT}")

    try:
        while True:
            device = random.choice(DEVICES)
            payload = {
                "deviceId": device["id"],
                "metricType": device["metric"],
                "value": random.choice(device["values"]),
                "sentAt": datetime.now(timezone.utc).isoformat()
            }
            topic = f"{TOPIC_PREFIX}/{device['site']}"
            client.publish(topic, json.dumps(payload), qos=1)
            print(f"[{topic}] {payload['deviceId']} -> {payload['metricType']}={payload['value']}")
            time.sleep(3)
    except KeyboardInterrupt:
        print("\nSimulator stopped.")
    finally:
        client.loop_stop()
        client.disconnect()

if __name__ == "__main__":
    main()
