import io
import os
import random
import uuid
from datetime import datetime, timezone

from minio import Minio
from PIL import Image

INTERVAL = float(os.getenv("INTERVAL_SECONDS", "2"))

# Defaults target the main docker-compose.yml from the host (local profile).
# Inside the compose network, override with MINIO_ENDPOINT=minio:9000.
MINIO_ENDPOINT = os.getenv("MINIO_ENDPOINT", "localhost:12003")
MINIO_ACCESS_KEY = os.getenv("MINIO_ACCESS_KEY", "vms-minio")
MINIO_SECRET_KEY = os.getenv("MINIO_SECRET_KEY", "vms-minio-PWD!")
MINIO_BUCKET = os.getenv("MINIO_BUCKET", "violations")

# Must match ref_violation_type.code (changelog 020)
VIOLATION_TYPES = ["BELT", "SPEED", "MOBILE", "LANE"]
# Must match ref_region id -> code (changelog 016). 0/UNK is left out on purpose.
REGIONS = {
    1: "SA-01", 2: "SA-02", 3: "SA-03", 4: "SA-04", 5: "SA-05", 6: "SA-06", 7: "SA-07",
    8: "SA-08", 9: "SA-09", 10: "SA-10", 11: "SA-11", 12: "SA-12", 14: "SA-14",
}


def random_vehicle_id(region_code, source_code="VIM"):
    """Enforcement vehicle id, scoped to its region, e.g. SA-01-VIM-0042."""
    return f"{region_code}-{source_code}-{random.randint(1, 50):04d}"

minio = Minio(MINIO_ENDPOINT, MINIO_ACCESS_KEY, MINIO_SECRET_KEY, secure=False)


def ensure_bucket():
    if not minio.bucket_exists(MINIO_BUCKET):
        minio.make_bucket(MINIO_BUCKET)


def upload_random_image(source_code):
    """Uploads a dummy JPEG under staging/<source>/ (same layout as StorageService) and returns the object key."""
    img = Image.new("RGB", (320, 240), tuple(random.randint(0, 255) for _ in range(3)))
    buf = io.BytesIO()
    img.save(buf, "JPEG")
    buf.seek(0)
    key = f"staging/{source_code.lower()}/{uuid.uuid4()}"
    minio.put_object(MINIO_BUCKET, key, buf, length=buf.getbuffer().nbytes, content_type="image/jpeg")
    return key


def random_violation(source_code="VIM"):
    """Payload shaped after violations (023) + violations_vim (028)."""
    region_id, region_code = random.choice(list(REGIONS.items()))  # vehicleId and regionId must agree
    return {
        "eventId": str(uuid.uuid4()),                            # external event id: generated once per event, reused on retries -> consumer dedups on it
        "source": source_code,                                   # ref_source.code
        "vehicleId": random_vehicle_id(region_code, source_code),  # violations_vim.vehicle_id (string, region-prefixed)
        "plateNumber": f"{''.join(random.choices('ABDEGHJKLNRSTUVXZ', k=3))}{random.randint(1000, 9999)}",  # NVARCHAR(20)
        "violatorId": f"{random.choice('12')}{random.randint(0, 999999999):09d}",  # VARCHAR(10), national/iqama id
        "violationType": random.choice(VIOLATION_TYPES),         # ref_violation_type.code
#         "regionId": region_id,                                   # ref_region.id (same region as vehicleId)
        "latitude": round(random.uniform(24.0, 25.0), 7),        # DECIMAL(10,7)
        "longitude": round(random.uniform(46.0, 47.0), 7),       # DECIMAL(10,7)
        "violationDate": datetime.now(timezone.utc).isoformat(),
        "imageKey": upload_random_image(source_code),            # violation_image_key VARCHAR(100)
    }
