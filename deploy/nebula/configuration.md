# Nebula Configuration and Secret Mapping

Create these through Nebula Project ConfigMap/Secret references. Never commit real values.

## ConfigMap: lottery-backend-config

```text
DEMO_MODE=true
DB_URL=jdbc:postgresql://lottery-postgres:5432/lottery_admin
REDIS_HOST=lottery-redis
REDIS_PORT=6379
MINIO_INTERNAL_ENDPOINT=http://lottery-minio:9000
MINIO_BUCKET=lottery-admin-demo
FRONTEND_ORIGIN=https://lottery.douwen.top
SPRING_LIFECYCLE_TIMEOUT_PER_SHUTDOWN_PHASE=30s
MANAGEMENT_HEALTH_PROBES_ENABLED=true
JAVA_TOOL_OPTIONS=-XX:+UseContainerSupport -XX:InitialRAMPercentage=25.0 -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai
```

`MINIO_INTERNAL_ENDPOINT` is used for upload/delete/read/bucket operations. Voucher content is authorized and streamed by Backend, so Nebula does not require a MinIO public endpoint.

## Secret: lottery-backend-secret

```text
DB_USERNAME
DB_PASSWORD
MINIO_ACCESS_KEY
MINIO_SECRET_KEY
JWT_SECRET
DEMO_ADMIN_PASSWORD
```

## Secret: lottery-postgres-secret

```text
POSTGRES_USER
POSTGRES_PASSWORD
```

The backend `DB_USERNAME`/`DB_PASSWORD` values must match the PostgreSQL Secret values, but they may be exposed under the application-specific names above.

## Secret: lottery-minio-secret

```text
MINIO_ROOT_USER
MINIO_ROOT_PASSWORD
```

The same actual credentials are referenced by the backend as `MINIO_ACCESS_KEY` and `MINIO_SECRET_KEY`. Use Nebula's existing registry credential/imagePullSecret mechanism for `registry.douwen.top`; never put registry passwords in this repository.

## Frontend configuration

The frontend has no production `VITE_API_BASE_URL`. React always calls `/api/v1`; Nginx proxies `/api/` to the runtime `BACKEND_UPSTREAM`. Set `BACKEND_UPSTREAM=http://lottery-backend:8080` in Nebula. Compose uses `http://backend:8080`.

## Compatibility and security

`MINIO_ENDPOINT` remains a backward-compatible fallback for older local configurations. `DEMO_MODE` must remain true. CORS remains an allowlist configured by `FRONTEND_ORIGIN`; it is not `*`. The normal browser path is same-origin through frontend Nginx, but the allowlist remains useful for local Vite development and diagnostics.
