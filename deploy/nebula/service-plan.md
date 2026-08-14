# Nebula Service Plan

Application: `lottery-admin`
Project: `lottery-demo`
Namespace: managed by the Nebula Project
Service type: Runtime Service
Image tags: immutable, for example `v0.1.0-nebula`

## 1. lottery-postgres

- Image: `postgres:16`
- Replica: 1; port 5432; ClusterIP; Gateway disabled
- Config: `POSTGRES_DB=lottery_admin`
- Secret: `POSTGRES_USER`, `POSTGRES_PASSWORD` from `lottery-postgres-secret`
- PVC: `lottery-postgres-data`, 10Gi, mount `/var/lib/postgresql/data`, StorageClass `<STORAGE_CLASS>`
- Health: PostgreSQL readiness before backend release

## 2. lottery-redis

- Image: `redis:7`
- Replica: 1; port 6379; ClusterIP; Gateway disabled
- Config: no application secret required in the Demo profile
- PVC: none in the first integration deployment

## 3. lottery-minio

- Image: `minio/minio@sha256:14cea493d9a34af32f524e538b8346cf79f3321eff8e708c1e2960462bd8936e` (the Compose-validated immutable digest)
- Replica: 1; ports 9000 API and 9001 Console; ClusterIP
- Command: `server /data --console-address ":9001"`
- Secret: `MINIO_ROOT_USER`, `MINIO_ROOT_PASSWORD` from `lottery-minio-secret`
- PVC: `lottery-minio-data`, 10Gi, mount `/data`, StorageClass `<STORAGE_CLASS>`
- Gateway: disabled; port 9000 is ClusterIP-only; never expose Console 9001

## 4. lottery-backend

- Image: `registry.douwen.top/lottery-admin/backend:v0.1.0-nebula`
- Replica: 1 for the first Flyway migration and integration release
- Port: 8080; ClusterIP; Gateway disabled for normal traffic
- ConfigMap: `lottery-backend-config`
- Secret: `lottery-backend-secret`
- Resources: requests `250m CPU / 512Mi`, limits `1000m CPU / 1Gi`
- Liveness: `GET /actuator/health/liveness` on port 8080
- Readiness: `GET /actuator/health/readiness` on port 8080

## 5. lottery-frontend

- Image: `registry.douwen.top/lottery-admin/frontend:v0.1.0-nebula`
- Replica: 1; port 80; ClusterIP
- Config: `BACKEND_UPSTREAM=http://lottery-backend:8080`
- Resources: requests `50m CPU / 64Mi`, limits `250m CPU / 256Mi`
- Gateway: `path /`, service port 80, TLS enabled, domain `lottery.douwen.top`

## Dependencies

```text
lottery-frontend -> lottery-backend
lottery-backend  -> lottery-postgres, lottery-redis, lottery-minio
```

Demo Project starting quota recommendation: at least 4 CPU cores, 8Gi memory, and 30Gi PVC capacity. These are planning values, not application hard requirements.
