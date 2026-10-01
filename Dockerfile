# X OS Media OS — FastAPI runtime image
#
# Default: lean core (requirements-api.txt) — cognitive_router auto-disables.
# Full install:  docker build --build-arg INSTALL_FULL=1 -t xos-services .
# Run:           docker run -p 8000:8000 xos-services
# Health:        curl http://localhost:8000/health
FROM python:3.12-slim

WORKDIR /app

# System deps: none strictly required (psycopg2-binary ships wheels).
# gcc is only pulled in for INSTALL_FULL builds that compile C extensions.
ARG INSTALL_FULL=0

COPY requirements-api.txt requirements-cognitive.txt requirements.txt ./

RUN pip install --no-cache-dir -r requirements-api.txt \
    && if [ "$INSTALL_FULL" = "1" ]; then \
         apt-get update \
         && apt-get install -y --no-install-recommends build-essential \
         && rm -rf /var/lib/apt/lists/* \
         && pip install --no-cache-dir -r requirements.txt; \
       fi

COPY xos_services/ ./xos_services/
COPY main.py ./
COPY tests/ ./tests/

ENV XOS_DATABASE_URL=""
EXPOSE 8000

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD python -c "import urllib.request,sys; sys.exit(0 if urllib.request.urlopen('http://127.0.0.1:8000/health', timeout=4).status==200 else 1)"

CMD ["uvicorn", "xos_services.main:app", "--host", "0.0.0.0", "--port", "8000"]
