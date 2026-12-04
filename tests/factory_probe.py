
import json, sys
from pathlib import Path
_ROOT = Path(__file__).resolve().parents[1]
if str(_ROOT) not in sys.path:
    sys.path.insert(0, str(_ROOT))
from fastapi.testclient import TestClient
import xos_services.main as m

c = TestClient(m.app)
ok = True
def check(name, cond, extra=""):
    global ok
    print(("PASS " if cond else "FAIL ") + name + (" | " + str(extra)[:200] if extra else ""))
    if not cond: ok = False

r = c.get("/api/v1/video-factory/pipeline")
check("pipeline 200", r.status_code == 200, r.status_code)
body = r.json()
check("pipeline 6 stages", body.get("stageCount") == 6, body.get("stageCount"))
keys = [s["key"] for s in body.get("stages", [])]
check("stage order", keys == ["discovery","content","audio","video","assembly","publish"], keys)

r = c.get("/api/v1/video-factory/tiers")
check("tiers 200", r.status_code == 200, r.status_code)
tiers = r.json()
check("tiers list", isinstance(tiers, list) and [t["level"] for t in tiers] == ["Essential","Professional","Enterprise"], [t.get("level") for t in tiers] if isinstance(tiers,list) else tiers)
check("qa_layers", tiers[0]["qa_layers"] == 2 and tiers[2]["qa_layers"] == 4)

r = c.get("/api/v1/video-factory/packages")
check("packages 200", r.status_code == 200, r.status_code)
check("packages rule", "four outputs" in r.json().get("rule","").lower(), r.json().get("rule"))

r = c.get("/api/v1/video-factory/revisions/Essential")
check("revisions 200", r.status_code == 200, r.status_code)
check("standard_revisions==1", r.json().get("standard_revisions") == 1, r.json())
check("revisions 404", c.get("/api/v1/video-factory/revisions/Unknown").status_code == 404)

r = c.post("/api/v1/video-factory/estimate", json={"sla":"Professional","complexity_factor":1.5,"ai_compute_cost":500000,"addons":200000})
check("estimate 200", r.status_code == 200, r.status_code)
b = r.json()
check("estimate total>0", b.get("total",0) > 0, b)
check("estimate savings not None", b.get("savings_vs_traditional") is not None, b)
check("estimate IRR", b.get("currency") == "IRR", b.get("currency"))

r = c.get("/api/v1/video-factory/health")
check("health 200", r.status_code == 200, r.status_code)
hb = r.json()
print("  health:", json.dumps(hb, ensure_ascii=False))

r = c.get("/api/v1/video-factory/discovery?keywords=%D9%85%D9%88%D9%84%D8%A7%D9%86%D8%A7%20%D8%BA%D8%B2%D9%84&max_results=3&source=mock")
check("discovery 200", r.status_code == 200, r.status_code)
db = r.json()
check("discovery items", db.get("count",0) >= 1, db.get("count"))
print("  discovery source:", db.get("source"), db.get("provider_status"))

r = c.get("/api/v1/video-factory/runs")
check("runs list 200", r.status_code == 200, r.status_code)

print("\nRESULT:", "ALL PASS" if ok else "FAILURES")
sys.exit(0 if ok else 1)
