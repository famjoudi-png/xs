
import sys, json
from pathlib import Path
_ROOT = Path(__file__).resolve().parents[1]
if str(_ROOT) not in sys.path:
    sys.path.insert(0, str(_ROOT))
from xos_services.video_factory.discovery import discover

out = Path(_ROOT) / "web" / "data" / "factory" / "_crawlee_probe"
res = discover(keywords=["molana ghazal"], max_results=3, source="crawlee", out_dir=out)
print("source:", res["source"])
print("count:", res["count"])
print("provider_status:", res["provider_status"])
for it in res["items"][:3]:
    print(" -", it["title"][:70], "| views:", it["views"], "| vid:", it["video_id"], "| dur:", it["duration"])
