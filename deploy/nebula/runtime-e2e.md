# Nebula Runtime Validation

## Service 360 checks

For every Service inspect Nebula Service 360: Deployment, Pods, Service, Gateway/Ingress, PVC, ConfigMap references, Secret references, logs, and metrics.

Release order is PostgreSQL → Redis → MinIO → backend → frontend. Kubernetes replaces Compose `depends_on` with readiness and restart behavior; no application-level dependency emulation is added.

## Probes and DNS diagnostics

Backend must answer:

```text
GET /actuator/health/liveness
GET /actuator/health/readiness
```

From a frontend Pod or Nebula Terminal, use an available tool to request `http://lottery-backend:8080/actuator/health`. From a backend Pod/diagnostic Pod, verify DNS for `lottery-postgres`, `lottery-redis`, and `lottery-minio`; use a temporary diagnostic Pod if the application image has no curl/wget.

## Full E2E through the frontend Gateway

Do not point E2E at `lottery-backend:8080`. Run through the public frontend Gateway:

```bash
BASE_URL=https://lottery.douwen.top \
python3 scripts/e2e_demo.py
```

The script registers/logs in a user and staff account, creates a store/game/order, runs the complete staff workflow, uploads a Demo voucher, GETs both authorized content endpoints through the frontend Gateway, and asserts the final order status is `COMPLETED`.

Voucher responses must be `HTTP 200`, have `image/jpeg` or `image/png`, and contain non-empty watermarked bytes. No MinIO public Gateway is required.

## Local regression

```bash
docker compose up -d --build backend frontend
BASE_URL=http://localhost:15173 python3 scripts/e2e_demo.py
```

Local Compose keeps backend host port 18080 and MinIO host port 19000 for debug/curl, but business traffic is same-origin: `/api/v1` → Nginx → `backend:8080` → `minio:9000`.

## Logs and rollout

Inspect backend logs for Demo mode, Flyway, PostgreSQL, Redis, MinIO and JWT startup without exposing credentials. During rolling release, graceful shutdown allows up to 30 seconds per phase. Use Nebula metrics and logs to confirm no request/error spike before Promote.
