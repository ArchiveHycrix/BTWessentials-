"""Optional maintainer audit. Only metadata is fetched. No audio is downloaded."""
from hashlib import sha1
import json
from pathlib import Path
from urllib.request import urlopen
from urllib.parse import urlsplit

def metadata(url, expected=None):
    parts = urlsplit(url)
    if parts.scheme != "https" or parts.hostname not in {"piston-meta.mojang.com", "launchermeta.mojang.com"}:
        raise ValueError("Unexpected metadata location")
    with urlopen(url, timeout=20) as response:
        data = response.read(4_000_001)
    if len(data) > 4_000_000 or (expected is not None and sha1(data).hexdigest() != expected):
        raise ValueError("Unexpected metadata size or hash")
    return json.loads(data)

manifest = metadata("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
version = next(v for v in manifest["versions"] if v["id"] == "1.6.4")
index = metadata(version["url"], version["sha1"])["assetIndex"]
if index["id"] != "legacy" or index["sha1"] != "770572e819335b6c0a053f8378ad88eda189fc14":
    raise ValueError("Review changed index before updating the pinned catalog")
objects = metadata(index["url"], index["sha1"])["objects"]
catalog = Path(__file__).resolve().parents[1]/"src/main/resources/archive_essentials/legacy.tsv"
rows = catalog.read_text(encoding="utf-8").splitlines()
for row in rows:
    name, digest, size = row.split("\t")
    obj = objects["sound/" + name]
    if (digest, int(size)) != (obj["hash"], obj["size"]):
        raise ValueError(name)
print("Verified", len(rows), "descriptors against Minecraft 1.6.4", index["id"], index["sha1"])
