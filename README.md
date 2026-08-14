# lottery_admin

数字选择 + 门店订单协同 + 后台管理技术演示平台。

> 本项目仅用于技术学习、作品集展示和系统架构实践，不提供真实交易服务。所有付款、凭证和订单流程均为模拟演示。

## Local Runtime Guide

Deployment targets: Docker Compose for the local reference runtime and Nebula/Kubernetes for the deployment-ready Service model. See [deploy/nebula/README.md](deploy/nebula/README.md) for the Nebula plan.

### 环境要求

需要 Docker Desktop、Docker Compose v2、Node.js 20+ 与 pnpm（前端本地检查可选）。本地 Backend 不要求安装 Maven，Compose 会使用 Java 21/Maven 镜像构建。

### 从零启动

```bash
cp .env.example .env
docker compose up -d --build
docker compose ps
```

本项目使用独立的 `lottery_admin` Compose project、network 与 volumes，不会操作其他 Docker 项目。默认 Host ports 为 PostgreSQL `15432`、Redis `16379`、MinIO API `19000`、MinIO Console `19001`、Backend `18080`、Frontend `15173`。

健康检查：

```bash
curl http://localhost:18080/actuator/health
curl http://localhost:18080/api/v1/system/health
```

前端地址：`http://localhost:15173`。Swagger：`http://localhost:18080/swagger-ui/index.html`。

### Demo 账号与验证

`DEMO_MODE=true` 时，local profile 会幂等初始化 `admin` 和示例门店；管理员密码由 `.env` 的 `DEMO_ADMIN_PASSWORD` 提供。快速检查：

```bash
make smoke
make e2e
```

E2E 使用 `RUNTIME-DEMO` 风格的唯一用户、员工、门店和数字规则，图片由脚本生成，仅用于演示，不代表真实彩票、支付或交易凭证。

### 测试与停止

```bash
make test             # Backend tests
make verify           # Backend clean verify
make frontend-check   # pnpm lint + pnpm build
make logs
docker compose down  # 不删除 volumes
```

不要使用 `docker compose down -v`，以便保留 PostgreSQL 与 MinIO Demo 数据。所有运行模式都要求 `DEMO_MODE=true`，否则后端拒绝启动。

### 本地开发（可选）

```bash
docker compose up -d postgres redis minio minio-init
cd backend
DEMO_MODE=true mvn spring-boot:run
```

前端：

```bash
cd frontend
pnpm install
pnpm dev
```

本地直接运行 Backend 时使用 `DB_URL=jdbc:postgresql://localhost:15432/lottery_admin`、`MINIO_INTERNAL_ENDPOINT=http://localhost:19000` 和 `FRONTEND_ORIGIN=http://localhost:15173`。本地直接运行 Frontend 时，React 仍然只请求 `/api/v1`；`pnpm dev` 通过 Vite proxy 将 `/api` 转发到 `localhost:18080`。Docker Compose 的 Nginx 则通过 `BACKEND_UPSTREAM=http://backend:8080` 代理，Voucher 图片也经由 Backend 读取内部 MinIO 后返回。

本地 Demo 管理员密码仅供演示；正式环境应使用 HttpOnly Secure Cookie 保存 Refresh Token，而当前前端 Demo 使用 localStorage 便于演示。

## Nebula Native Build

Repository: `https://github.com/wenj3119/lottery_admin` (`wenj3119/lottery_admin`)

Nebula 从同一个 GitHub Repository 创建两个相互独立的 Kaniko Build：

| Build Name | Context | Dockerfile | Image |
| --- | --- | --- | --- |
| `lottery-backend` | `backend` | `Dockerfile` | `registry.douwen.top/lottery-admin/backend:<tag>` |
| `lottery-frontend` | `frontend` | `Dockerfile` | `registry.douwen.top/lottery-admin/frontend:<tag>` |

两个 Dockerfile 均只依赖各自 Context 内的文件。Frontend Dockerfile 会在容器构建阶段安装依赖并运行 `pnpm build`，不依赖仓库或宿主机预先生成的 `frontend/dist`。

镜像必须使用不可变 tag，推荐 `git-<short-sha>`，例如 `registry.douwen.top/lottery-admin/backend:git-a1b2c3d`；不要使用 `latest`。`lottery-postgres`、`lottery-redis` 和 `lottery-minio` 直接使用固定官方镜像，不进入 Repository → Build → Artifact 流程。
