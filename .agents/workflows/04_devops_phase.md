# 📋 Phase 4 Execution Workflow: Universal DevOps & Cloud Automation

## 1. Objective
**Agent 4 (DevOps & Platform SRE)** packages, automates, and deploys the service(s) for the deployment targets chosen in `docs/PROJECT_CHARTER.md`—supporting any stack cleanly.

---

## 2. Step-by-Step DevOps Sequence

### Step 4.1: Local Workstation Runners (Windows & Unix)
1. Create `.env.example` and local runner scripts (`scripts/run-local.ps1` and/or `scripts/run-local.sh` + `stop-local.ps1`).
2. Boot required backing containers (DB, Redis, Kafka/RabbitMQ) and start the app using the stack's native command (`mvn`/`java -jar`, `uvicorn`, `gunicorn`, `pnpm start`, `go run`).

### Step 4.2: Multi-Stage Non-Root `Dockerfile`
1. Create a minimal, non-root multi-stage `Dockerfile` matching the stack in `STACK_ADAPTERS.md` (or configure Jib for Java multi-module repos).
2. Add `.dockerignore` to exclude `.git`, caches, virtualenvs, and `node_modules`.

### Step 4.3: Docker Compose Stack (`docker-compose.yml`)
1. Define app service(s) + backing infra (DB, Redis, Broker) with explicit `healthcheck` definitions and `depends_on: condition: service_healthy`.
2. Add CPU/memory resource limits and expose health/metrics ports.

### Step 4.4: CI/CD, Kubernetes & Helm (When Selected in Charter)
1. Create `.github/workflows/ci.yml` running lint, unit/integration tests (`>= 80%`), and Docker build check.
2. When `k8s` or `helm` is selected: generate `k8s/` manifests (Namespace, ConfigMap, Secret, Deployment with `/health/live` & `/health/ready` probes, Service, HPA) and optional `helm/` chart.

### Step 4.5: Interactive Gate 4
Present **Gate 4** summary and ask the user:
1. Run local/container smoke check? (`yes` / `no`)
2. Run k6 Load Test Certification? (`100rps` / `1000rps` / `skip`)
