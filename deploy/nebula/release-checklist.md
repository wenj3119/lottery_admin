# Nebula Release Checklist

1. Create Project `lottery-demo` and select the target cluster; let Nebula manage the Namespace.
2. Create Application `lottery-admin`.
3. Configure registry credentials/imagePullSecret if required.
4. Release `lottery-postgres`; confirm Pod Running, PVC Bound, and Service endpoints.
5. Release `lottery-redis`; confirm Pod Running and Service endpoint.
6. Release `lottery-minio`; confirm PVC/API readiness and initialize bucket `lottery-admin-demo` through the existing application/runtime process.
7. Create backend ConfigMap/Secret references, then release `lottery-backend`.
8. Confirm backend logs show `DEMO_MODE=true`, Flyway success, database connectivity, Redis availability, MinIO initialization, and no secrets. Confirm both actuator probes are Ready.
9. Release `lottery-frontend` with `BACKEND_UPSTREAM=http://lottery-backend:8080`.
10. Configure the frontend Gateway at `/`, service port 80, TLS enabled, domain `lottery.douwen.top`.
11. Confirm MinIO remains ClusterIP-only; do not create a MinIO Gateway and do not expose port 9001.
12. Run the runtime checks in [runtime-e2e.md](runtime-e2e.md).
13. Release a new immutable image tag through Nebula Release for changes; use Promote/Rollback there, not mutable tags.

Rollback application images to the previous Nebula release after checking Flyway schema compatibility. Flyway is forward-only; database rollback is a separate operation and is not implied by application rollback.
