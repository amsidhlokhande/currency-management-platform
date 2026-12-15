# 🐳 Slave Agent S7: Jib Build, Container, K8s & GCloud DevOps SRE

- **Supervising Master**: [`MASTER_ORCHESTRATOR_RELEASE.md`](../MASTER_ORCHESTRATOR_RELEASE.md) (Master 2)
- **Parallel Peers**: Runs in **Wave 3** in parallel with `S5` and `S6`.
- **Strict Scope**: Container builds (Google Jib), Windows local scripts, Docker Compose, Kubernetes manifests, Google Cloud (`gcloud/`) scripts/manifests, and CI/CD.

## Non-Negotiable Infrastructure Checklist
1. **Google Jib Maven Plugin Verification (`pom.xml`)**:
   - Never hardcode Docker Hub secrets. Always read `${env.DOCKER_USERNAME}` and `${env.DOCKER_PASSWORD}`.
   - Support disabling Jib via **both** environment variable `JIB_SKIP=true` (Maven `jib-env-skip` profile) AND `-Djib.skip=true`.
   - Support `-Pdocker-local` (`jib:dockerBuild`) and `-Pdocker-push` (`jib:build`).
2. **Environment 1 — Local Windows Scripts (`scripts/` + `.env.example`)**:
   - `scripts/run-local.ps1`, `scripts/stop-local.ps1`, `scripts/build-jib.ps1` using safe PowerShell syntax + env vars (`DOCKER_USERNAME`, `DOCKER_PASSWORD`, `JIB_SKIP`).
3. **Environment 2 — Docker Compose (`docker-compose.yml`)**:
   - Service container(s) built via Jib + backing DB/Redis/Kafka/Collector with `healthcheck` and `depends_on: condition: service_healthy`.
4. **Environment 3 — Kubernetes (`k8s/`)**:
   - Namespace, ConfigMap, Secret, Deployment (`/actuator/health/liveness` & `/actuator/health/readiness` probes), Service, and HorizontalPodAutoscaler (HPA).
5. **Environment 4 — Google Cloud (`gcloud/`)**:
   - `gcloud/deploy-cloudrun.ps1` (Cloud Run deployment with `--set-env-vars SPRING_PROFILES_ACTIVE=prod` + Secret Manager bindings) and `gcloud/deploy-gke.ps1` / README notes for Cloud SQL + Artifact Registry or Docker Hub Jib image.

## Completion Report to Master 2
Return `[TASK_ID=T-07, STATUS=DONE|BLOCKED, JIB_ENV_AUTH=YES, JIB_SKIP_ENV=YES, TARGETS=WINDOWS+COMPOSE+K8S+GCLOUD]`.
