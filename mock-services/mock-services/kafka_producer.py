import json
import os
import time

from kafka import KafkaProducer

from common import INTERVAL, ensure_bucket, random_violation

# Defaults target the main docker-compose.yml from the host (EXTERNAL listener).
# Inside the compose network, override with KAFKA_BOOTSTRAP=vms-kafka:29092.
BOOTSTRAP = os.getenv("KAFKA_BOOTSTRAP", "localhost:12005")
TOPIC = os.getenv("KAFKA_TOPIC", "violations")

# How many messages to send before exiting. 0 = loop forever.
MAX_MESSAGES = int(os.getenv("MAX_MESSAGES", "1"))

ensure_bucket()
producer = KafkaProducer(
    bootstrap_servers=BOOTSTRAP,
    key_serializer=lambda k: k.encode(),
    value_serializer=lambda v: json.dumps(v).encode(),
    retries=10,
)

sent = 0
try:
    while MAX_MESSAGES == 0 or sent < MAX_MESSAGES:
        v = random_violation("VIM")
        meta = producer.send(TOPIC, key=v["eventId"], value=v,
                             headers=[("eventId", v["eventId"].encode())]).get(timeout=30)
        sent += 1
        print(f"[kafka] sent #{sent} {v['eventId']} {v['violationType']} -> "
              f"{TOPIC} (partition {meta.partition}, offset {meta.offset})", flush=True)
        print(json.dumps(v, indent=2), flush=True)
        if MAX_MESSAGES == 0 or sent < MAX_MESSAGES:
            time.sleep(INTERVAL)
finally:
    producer.flush()
    producer.close()
