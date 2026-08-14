# Build and Publish Images

## Nebula Native Build

Configure the GitHub repository as `https://github.com/wenj3119/lottery_admin` and create two Kaniko builds:

| Build Name | Context | Dockerfile | Output image |
| --- | --- | --- | --- |
| `lottery-backend` | `backend` | `Dockerfile` | `registry.douwen.top/lottery-admin/backend:<tag>` |
| `lottery-frontend` | `frontend` | `Dockerfile` | `registry.douwen.top/lottery-admin/frontend:<tag>` |

Both contexts are self-contained. The frontend build compiles the Vite application inside its Docker multi-stage build and does not consume a host-generated `dist` directory.

Confirm the target cluster architecture before building:

```bash
kubectl get nodes \
  -o custom-columns=NAME:.metadata.name,ARCH:.status.nodeInfo.architecture
```

The Dockerfiles use Java 21/Maven and Nginx base images with standard multi-platform support. For an `amd64` target, publish immutable tags from the repository root:

```bash
docker buildx build \
  --platform linux/amd64 \
  -t registry.douwen.top/lottery-admin/backend:v0.1.0-nebula \
  -f backend/Dockerfile \
  --push \
  backend

docker buildx build \
  --platform linux/amd64 \
  -t registry.douwen.top/lottery-admin/frontend:v0.1.0-nebula \
  -f frontend/Dockerfile \
  --push \
  frontend
```

The frontend image does not receive `VITE_API_BASE_URL`; `BACKEND_UPSTREAM` is resolved by the official Nginx entrypoint from `/etc/nginx/templates/default.conf.template` at container startup.

If the registry requires authentication, configure the Nebula Project's existing registry credential/imagePullSecret capability and local Docker registry login separately. Do not store credentials here. Do not use `latest` for Nebula releases.

For Nebula releases, prefer immutable `git-<short-sha>` tags such as `git-a1b2c3d`; never use `latest`. If Nebula generates tags automatically, retain its immutable generated tag.
