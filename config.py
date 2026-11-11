"""
پیکربندی و لایهٔ مقاوم فراخوانی مدل — ایجنت هژی

دو تصمیم مهم اینجاست:

۱. اسم هیچ مدلی داخل کد هاردکد نشده. همه از .env می‌آیند.
   انویدیا مدل‌ها را سریع بازنشسته می‌کند؛ با این کار، تعویض مدل
   یعنی عوض کردن یک خط در .env، نه دست زدن به کد.

۲. فراخوانی مدل هیچ‌وقت برنامه را نمی‌کشد. اول صبر می‌کند و دوباره
   امتحان می‌کند، بعد می‌رود سراغ مدل جایگزین، و اگر هیچ‌کدام جواب
   ندادند None برمی‌گرداند تا ایجنت بتواند تصمیم امن بگیرد.
"""

import os
import time
import random
import requests
from dotenv import load_dotenv
from langchain_openai import ChatOpenAI

load_dotenv()

API_KEY = os.getenv("NVIDIA_API_KEY")
BASE_URL = os.getenv("NVIDIA_BASE_URL", "https://integrate.api.nvidia.com/v1")
EMBED_MODEL = os.getenv("EMBED_MODEL", "D:/hf_cache/bge-m3-local")

# Ollama (local) — provider.native وقتی NVIDIA در دسترس نیست
OLLAMA_BASE_URL = os.getenv("OLLAMA_BASE_URL", "http://localhost:11434/v1")
OLLAMA_API_KEY = os.getenv("OLLAMA_API_KEY", "ollama")

if not API_KEY:
    print("[config] NVIDIA_API_KEY تنظیم نشده — Ollama لوکال به‌عنوان provider.native استفاده می‌شود.")


def _chain(primary_key, fallback_key):
    primary = os.getenv(primary_key, "")
    extras = os.getenv(fallback_key, "")
    models = [primary] + [m.strip() for m in extras.split(",") if m.strip()]
    return [m for m in models if m]


GEN_CHAIN = _chain("GEN_MODEL", "GEN_FALLBACKS")
FAST_CHAIN = _chain("FAST_MODEL", "FAST_FALLBACKS")

# زنجیره‌های Ollama (مدل‌های لوکال) — پیش‌فرض‌های فعال روی این دستگاه
OLLAMA_GEN_CHAIN = _chain("OLLAMA_GEN_MODEL", "OLLAMA_GEN_FALLBACKS") or ["hermes3:3b"]
OLLAMA_FAST_CHAIN = _chain("OLLAMA_FAST_MODEL", "OLLAMA_FAST_FALLBACKS") or ["hermes3:3b"]

CHROMA_DIR = "./chroma_db"
COLLECTION = "hozhi_scripts"

# مدل سریع باید سریع شکست بخورد تا زود برویم سراغ جایگزین.
# مدل بزرگ فرصت بیشتری می‌گیرد چون جواب طولانی می‌سازد.
# Ollama روی GTX 1060 ۶ گیگ لود کند است — timeout طولانی‌تر.
FAST_TIMEOUT = 90
GEN_TIMEOUT = 300

_cache = {}


def _llm(model_id, temperature, timeout, use_ollama=False):
    key = (model_id, temperature, timeout, use_ollama)
    if key not in _cache:
        if use_ollama:
            # Ollama از طریق درخواست raw صدا می‌زند (ChatOpenAI با Ollama ۵۰۳ می‌دهد)
            _cache[key] = {
                "model": model_id,
                "temperature": temperature,
                "timeout": timeout,
            }
        else:
            _cache[key] = ChatOpenAI(
                model=model_id,
                base_url=BASE_URL,
                api_key=API_KEY,
                temperature=temperature,
                timeout=timeout,
                max_retries=0,   # خودمان مدیریت می‌کنیم
            )
    return _cache[key]


def _call_ollama(cfg, prompt):
    """فراخوانی مستقیم Ollama از طریق /api/chat (بدون ChatOpenAI)."""
    r = requests.post(
        "http://localhost:11434/api/chat",
        json={
            "model": cfg["model"],
            "messages": [{"role": "user", "content": prompt}],
            "stream": False,
            "options": {"temperature": cfg["temperature"]},
        },
        timeout=cfg["timeout"],
    )
    r.raise_for_status()
    return (r.json().get("message", {}).get("content") or "").strip()


def call(prompt, fast=False, temperature=0.0, log=None):
    """
    یک فراخوانی مقاوم.
    اول زنجیره NVIDIA (اگر کلید تنظیم شده باشد)، بعد Ollama لوکال.
    اگر هیچ‌کدام نشد، None — نه کرش.
    """
    # ۱) تلاش از NVIDIA
    if API_KEY:
        chain = FAST_CHAIN if fast else GEN_CHAIN
        timeout = FAST_TIMEOUT if fast else GEN_TIMEOUT

        for model_id in chain:
            wait = 4
            for attempt in range(3):
                try:
                    out = _llm(model_id, temperature, timeout).invoke(prompt).content
                    out = (out or "").strip()
                    if not out:
                        raise ValueError("جواب خالی")
                    if log is not None:
                        log.append(f"مدل (NVIDIA): {model_id}")
                    return out
                except Exception as e:
                    msg = str(e)
                    if ("429" in msg or "Too Many Requests" in msg) and attempt < 2:
                        time.sleep(wait + random.uniform(0, 1.5))
                        wait *= 2
                        continue
                    if log is not None:
                        log.append(f"{model_id} (NVIDIA) نشد ({type(e).__name__}) — بعدی")
                    break

    # ۲) بازگشت به Ollama لوکال (درخواست raw، نه ChatOpenAI)
    chain = OLLAMA_FAST_CHAIN if fast else OLLAMA_GEN_CHAIN
    timeout = FAST_TIMEOUT if fast else GEN_TIMEOUT

    for model_id in chain:
        wait = 4
        for attempt in range(3):
            try:
                cfg = _llm(model_id, temperature, timeout, use_ollama=True)
                out = _call_ollama(cfg, prompt)
                out = (out or "").strip()
                if not out:
                    raise ValueError("جواب خالی")
                if log is not None:
                    log.append(f"مدل (Ollama): {model_id}")
                return out
            except Exception as e:
                if log is not None:
                    log.append(f"{model_id} (Ollama) نشد ({type(e).__name__}) — بعدی")
                break

    if log is not None:
        log.append("هیچ مدلی جواب نداد — مسیر امن")
    return None


def embedder():
    """امبدینگ لوکال. رایگان، بدون ریت‌لیمیت، بدون تاریخ انقضا."""
    from langchain_huggingface import HuggingFaceEmbeddings
    return HuggingFaceEmbeddings(
        model_name=EMBED_MODEL,
        model_kwargs={"device": "cpu"},
        encode_kwargs={"normalize_embeddings": True},
    )
