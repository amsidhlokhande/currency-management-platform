# 📋 Phase 4 Execution Workflow: DevOps Automation & Deployment

## 1. Overview & Objective
In this phase, **Agent 4 (DevOps Engineer)** publishes the centralized Parent POM to Artifactory, automates deployment across 5 targets, configures Kafka and Redis infrastructure, and integrates Agent 5's automated k6 load testing quality gate into the deployment pipeline.

---

## 2. Step-by-Step DevOps Implementation Sequence

### Step 4.1: Publish Central Parent POM to Artifactory / Nexus
1. Configure `settings-artifactory.xml` with enterprise repository credentials.
2. In `corporate-microservice-parent/`:
   ```powershell
   Write-Host "📦 Publishing Central Parent POM & BOM to Corporate Artifactory..." -ForegroundColor Cyan
   mvn clean deploy -DskipTests -s settings-artifactory.xml
   ```
3. Verify that child microservices can resolve the parent artifact from Artifactory.

---

### Step 4.2: Target 1 - Local Windows Laptop Deployment
1. Update `scripts/run-local.ps1` to launch:
   - MySQL 8.0 container on port 3306.
   - Redis 7.0 container on port 6379 for rate limiting and deduplication.
   - Apache Kafka (KRaft mode) on port 9092.
2. Execute `mvn clean package -DskipTests`.
3. Launch services in dependency order using `Start-Process powershell`:
   1. Config Server (`:8888`)
   2. Discovery Server (`:8761`)
   3. Currency Exchange Service (`:8000`)
   4. Currency Conversion Service (`:8100`)
   5. Spring Cloud Gateway (`:8080`)
4. Create `scripts/stop-local.ps1` to cleanly terminate Java and infrastructure processes.

---

### Step 4.3: Target 2 - Docker Image Building, Tagging & Docker Hub Registry Publishing
1. Each microservice directory contains a hardened, multi-stage/alpine `Dockerfile` (`eclipse-temurin:21-jre-alpine` + unprivileged `appuser`).
2. Build and package all modules with Java 21:
   ```powershell
   mvn clean package -DskipTests
   ```
3. Build and tag images with your Docker Hub repository:
   ```powershell
   docker login -u "<YOUR_DOCKERHUB_USERNAME>"
   
   $modules = @("discovery-server", "config-server", "currency-exchange-service", "currency-conversion-service", "api-gateway")
   foreach ($mod in $modules) {
       docker build -t "<YOUR_DOCKERHUB_USERNAME>/${mod}:1.0.0" -t "<YOUR_DOCKERHUB_USERNAME>/${mod}:latest" "./$mod"
   }
   ```
4. Push all images to Docker Hub repository:
   ```powershell
   foreach ($mod in $modules) {
       docker push "<YOUR_DOCKERHUB_USERNAME>/${mod}:1.0.0"
       docker push "<YOUR_DOCKERHUB_USERNAME>/${mod}:latest"
   }
   ```
5. Or run the turnkey automation script:
   ```powershell
   .\scripts\build-and-push-docker.ps1 -DockerHubUsername "<YOUR_DOCKERHUB_USERNAME>" -Version "1.0.0"
   ```
6. **High-Speed Jib Containerization & Docker Hub Publishing**:
   - Environment variables required: `DOCKER_USERNAME` and `DOCKER_PASSWORD`.
   - **Build & Push All Services Concurrently**: `mvn compile jib:build -DskipTests -T 1C`
   - **Lifecycle Push Profile**: `mvn clean install -Pdocker-push -DskipTests -T 1C`
   - **Local Docker Daemon Profile**: `mvn clean install -Pdocker-local -DskipTests -T 1C`
   - **Push Existing Without Recompiling**: `mvn jib:build -DskipTests -T 1C`
   - **Single Service**: `mvn compile jib:build -pl <service-name> -am -DskipTests`
   - Detailed guide: See [.agents/DEVOPS_AGENT.md](file:///C:/Users/amsid/projects/java_projects/currency-management-service/.agents/DEVOPS_AGENT.md#34-centralized-google-jib-containerization--high-speed-workflows).

---

### Step 4.4: Target 3 - Docker Compose Stack with Kafka & Redis
1. Maintain root `docker-compose.yml` declaring:
   - `mysql`: Image `mysql:8.0`, auto-loads seed DDL, includes healthcheck.
   - `redis`: Image `redis:7-alpine`, configured for high-concurrency rate limiting.
   - `kafka`: Image `bitnami/kafka:3.7` in KRaft mode.
   - `discovery-server`: Includes `/actuator/health` healthcheck.
   - `currency-exchange-service`: Depends on `mysql`, `kafka`, and `discovery-server`.
   - `currency-conversion-service`: Depends on `currency-exchange-service`, `kafka`, and `redis`.
   - `api-gateway`: Tuned for 1000+ RPS, depends on `redis` and `discovery-server`.
2. Verification commands:
   - `docker compose up -d --build`
   - `docker compose ps`

---

### Step 4.5: Target 4 & 5 - Kubernetes & Production Helm Charts
1. Kubernetes manifests in `k8s/`:
   - ConfigMaps, Secrets, Deployments, ClusterIP Services.
   - `07-hpa.yaml`: HorizontalPodAutoscaler scaling Gateway and Conversion pods between 2 and 10 replicas under 1000+ RPS load.
   - Gateway exposed via LoadBalancer on port 8080.
2. Helm Chart in `helm/currency-management/`:
   - Parameterized `values.yaml` for environment-specific deployment (`dev`, `uat`, `prod`).

---

### Step 4.6: Automated CI/CD Load Testing Gate (Agent 5 Handshake)
After deployment succeeds in the staging environment, invoke Agent 5's automated k6 suite:
```powershell
Write-Host "⚡ Triggering Agent 5 Automated Load Test Gate (Target: 1000+ RPS)..." -ForegroundColor Cyan
k6 run --out json=load-test-results.json .agents/templates/k6-load-test.js

if ($LASTEXITCODE -ne 0) {
    Write-Error "❌ Deployment halted: System failed 1000+ RPS load testing thresholds."
    exit 1
}
Write-Host "✅ Performance Gate Passed! Ecosystem certified for production." -ForegroundColor Green
```

---

### Step 4.7: Phase 4 Quality Gate
- [ ] Central Parent POM successfully deployed to Artifactory.
- [ ] Docker Compose boots all services, Kafka, Redis, and MySQL with healthy status.
- [ ] Kubernetes pods pass liveness and readiness probe checks.
- [ ] Automated k6 load test gate passes with zero dropped requests (HTTP 529 = 0).
