# lottery_admin — Nebula Deployment Readiness

This directory prepares the Demo-only `lottery_admin` application for Nebula Enterprise Service Cloud. The application images use Nebula Repository → Kaniko Build → Artifact → Release; no raw Kubernetes YAML is required.

## Native Build architecture

Repository: `https://github.com/wenj3119/lottery_admin` (`wenj3119/lottery_admin`)

```text
GitHub: wenj3119/lottery_admin
        |
        +------------------------+
        |                        |
        v                        v
Backend Build               Frontend Build
name=lottery-backend        name=lottery-frontend
context=backend             context=frontend
dockerfile=Dockerfile       dockerfile=Dockerfile
        |                        |
        v                        v
       Kaniko                   Kaniko
        |                        |
        +-----------+------------+
                    |
                    v
          registry.douwen.top
                    |
                    v
                 Artifact
                    |
                    v
                  Release
```

Output images:

- `registry.douwen.top/lottery-admin/backend:<tag>`
- `registry.douwen.top/lottery-admin/frontend:<tag>`

Use immutable tags such as `git-<short-sha>` and never `latest`. If Nebula generates the build tag, use the platform-generated immutable tag without changing Nebula for this repository.

## Architecture

```mermaid
flowchart TD
  B[Browser] --> F[lottery-frontend]
  F -->|/api proxy| A[lottery-backend]
  A --> P[lottery-postgres]
  A --> R[lottery-redis]
  A --> M[lottery-minio:9000]
  A -->|authorized image stream| B
```

All five services live in one Nebula Project-managed Namespace:
`lottery-postgres`, `lottery-redis`, `lottery-minio`, `lottery-backend`, and `lottery-frontend`.

Only one public endpoint is needed:

- `https://lottery.douwen.top` — frontend, API gateway, and SPA.

Backend, PostgreSQL, Redis, MinIO API port 9000, and MinIO Console port 9001 remain internal.

## Documents

- [service-plan.md](service-plan.md) — Nebula Application/Service definitions and dependencies.
- [configuration.md](configuration.md) — ConfigMap/Secret and environment mapping.
- [build-images.md](build-images.md) — local/buildx image publishing to `registry.douwen.top`.
- [release-checklist.md](release-checklist.md) — ordered Project/Application/Service release process.
- [runtime-e2e.md](runtime-e2e.md) — readiness checks, diagnostics, and full E2E.

## Image sources

Only `lottery-backend` and `lottery-frontend` use Repository → Build → Artifact. `lottery-postgres`, `lottery-redis`, and `lottery-minio` reference the fixed official images listed in [service-plan.md](service-plan.md) and do not pass through a repository build.

The application remains Demo-only. `DEMO_MODE=true` is mandatory; the backend refuses startup otherwise. PostgreSQL and MinIO are single-replica PVC-backed integration services, not production HA designs.

## Rollback

Use immutable image tags such as `v0.1.0-nebula` and promote/rollback through Nebula Release. Application rollback is separate from database rollback. Flyway migrations are forward-only; before rolling an application image back, confirm schema backward compatibility.
