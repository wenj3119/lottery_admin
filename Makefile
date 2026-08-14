.PHONY: up down ps logs infra test backend-test verify frontend-check smoke e2e

up:
	docker compose up -d --build

down:
	docker compose down

ps:
	docker compose ps

logs:
	docker compose logs --tail=200

infra:
	docker compose up -d postgres redis minio minio-init

backend-test:
	cd backend && DEMO_MODE=true mvn clean test

test: backend-test

verify:
	cd backend && DEMO_MODE=true mvn clean verify

frontend-check:
	cd frontend && pnpm lint && pnpm build

smoke:
	./scripts/runtime-smoke.sh

e2e:
	python3 scripts/e2e_demo.py
