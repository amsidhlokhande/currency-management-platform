# 🚀 Enterprise Deployment & Operations Runbook

> 🎬 **Executive Architecture View**: Open **[ARCHITECTURE_PORTAL.html](ARCHITECTURE_PORTAL.html)** for the interactive visual walkthrough and global search.
>
> This runbook provides turnkey instructions to launch, deploy, verify, and monitor the **Currency Management Platform** across **Local Workstations**, **Docker Desktop**, and **Kubernetes**—enabling one-command operational readiness.

## 🌟 Operational Readiness Highlights

| Operational Pillar | Capability | Leadership & Governance Value |
| :--- | :--- | :--- |
| **One-Command Rollout** | Automated PowerShell scripts for local startup, Docker builds, and Kubernetes deployment | Cuts environment setup from hours to minutes with repeatable consistency |
| **Zero-Downtime Health Probes** | Automated readiness & liveness monitoring across all 5 services | Prevents routing customer traffic to unhealthy instances |
| **Single-Pane Cluster Visibility** | Pre-configured Kubernetes Dashboard with automated admin access setup | Real-time executive and SRE visibility into pods, scaling, and health |
| **Fast Parallel Containerization** | Multi-threaded container builds with layer caching | Accelerates CI/CD delivery and emergency CVE patching across services |

---

## 📑 Table of Contents
1. [Prerequisites & Environment Setup](#1-prerequisites--environment-setup)
2. [Workflow A: Run Locally as Standalone Java Processes](#2-workflow-a-run-locally-as-standalone-java-processes)
3. [Workflow B: Build & Run via Docker Desktop](#3-workflow-b-build--run-via-docker-desktop)
4. [Workflow C: Deploy to Kubernetes (Docker Desktop K8s)](#4-workflow-c-deploy-to-kubernetes-docker-desktop-k8s)
5. [Kubernetes Dashboard Setup & Single-Pane Monitoring](#5-kubernetes-dashboard-setup--single-pane-monitoring)
6. [Container Image Creation & Docker Hub Publishing](#6-container-image-creation--docker-hub-publishing)
7. [Scripts Reference Directory](#7-scripts-reference-directory)
8. [Troubleshooting & FAQs](#8-troubleshooting--faqs)

---

## 1. Prerequisites & Environment Setup

Ensure the following tools are installed on your Windows machine:

| Tool | Recommended Version | Verification Command |
| :--- | :--- | :--- |
| **Java Development Kit (JDK)** | Java 21 LTS | `java -version` |
| **Apache Maven** | 3.9+ | `mvn -version` |
| **Docker Desktop** | 4.30+ | `docker version` |
| **Kubernetes CLI (`kubectl`)**| v1.28 - v1.36 | `kubectl version --client` |
| **PowerShell** | 5.1 or 7.x | `$PSVersionTable.PSVersion` |

> [!TIP]
> **PowerShell Execution Policy**: If Windows blocks running `.ps1` scripts, run:
> ```powershell
> Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned
> ```
> Or pass `-ExecutionPolicy Bypass` when executing:
> ```powershell
> powershell -ExecutionPolicy Bypass -File .\scripts\<script-name>.ps1
> ```

---

## 2. Workflow A: Run Locally as Standalone Java Processes

Ideal for rapid local feature development and debugging in IntelliJ IDEA / VS Code.

### Step 1: Start Supporting Infrastructure
Start MySQL, Redis, and Kafka using Docker Compose:
```powershell
docker compose up -d mysql redis kafka
```

### Step 2: Build All Modules
```powershell
mvn clean install -DskipTests -T 1C
```

### Step 3: Launch Microservices in Order
Run the automated local launch script:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run-local.ps1
```
*Startup Sequence:*
1. **Discovery Server** (`http://localhost:8761`)
2. **Config Server** (`http://localhost:8888`)
3. **Currency Exchange Service** (`http://localhost:8000`)
4. **Currency Conversion Service** (`http://localhost:8100`)
5. **API Gateway** (`http://localhost:8080`)

### Step 4: Stop All Local Services
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop-local.ps1
```

---

## 3. Workflow B: Build & Run via Docker Desktop

Builds lightweight container images using Google Jib or Dockerfiles, and runs the entire multi-container topology.

### Step 1: Build Images Locally into Docker Daemon
Run parallel independent builds for all 5 services:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build-local-docker.ps1
```
*Or via standard Maven lifecycle profile:*
```powershell
mvn clean install -Pdocker-local -DskipTests -T 1C
```

### Step 2: Start Full Stack with Docker Compose
```powershell
docker compose up -d
```

### Step 3: Verify Running Containers
```powershell
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

---

## 4. Workflow C: Deploy to Kubernetes (Docker Desktop K8s)

Deploys the production topology with Horizontal Pod Autoscalers (HPA), zero-downtime rolling updates, and complete cluster resilience.

### Step 1: Verify Kubernetes is Enabled in Docker Desktop
1. Open Docker Desktop Settings ➔ **Kubernetes**.
2. Ensure **"Enable Kubernetes"** is checked.
3. Verify context:
   ```powershell
   kubectl config current-context
   # Output must be: docker-desktop
   ```

### Step 2: Execute One-Click Deployment Script
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\deploy-k8s.ps1
```

### Step 3: Verify All Pods
```powershell
kubectl get pods -n currency-platform -o wide
```
*Expected Output:*
```text
NAME                                           READY   STATUS    RESTARTS   AGE
api-gateway-675d9bc5f-8s2l8                    1/1     Running   0          5m
api-gateway-675d9bc5f-zzn2g                    1/1     Running   0          5m
config-server-5d7d5b5d86-r6sff                 1/1     Running   0          18h
currency-conversion-service-684fd684c9-j7n9b   1/1     Running   0          8m
currency-conversion-service-684fd684c9-l9vlq   1/1     Running   0          7m
currency-exchange-service-5487465b8c-f44rm     1/1     Running   0          7m
currency-exchange-service-5487465b8c-lcxbf     1/1     Running   0          8m
discovery-server-5f9d4b4dbb-z5srr              1/1     Running   0          18h
kafka-6f6d7fc445-86mfb                         1/1     Running   0          17m
mysql-b665f8cc9-pzxlw                          1/1     Running   0          18h
redis-5c84f4559d-dmtlt                         1/1     Running   0          18h
```

### Step 4: Tear Down Kubernetes Resources
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\teardown-k8s.ps1
```

---

## 5. Kubernetes Dashboard Setup & Single-Pane Monitoring

Monitor all Deployments, Pods, Logs, ConfigMaps, and Metrics from a single modern web UI without writing `kubectl` commands.

### Step 1: Deploy Kubernetes Dashboard
```powershell
kubectl apply -f k8s/05-kubernetes-dashboard.yaml
```

### Step 2: Open Dashboard in Browser
Navigate to:
👉 **[https://localhost:8443](https://localhost:8443)**

> [!NOTE]
> Since the dashboard generates a local self-signed TLS certificate, click **"Advanced"** and select **"Proceed to localhost (unsafe)"**.

### Step 3: Generate & Copy Admin Token
Run the automated token generator (copies token automatically to your Windows clipboard):
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\get-dashboard-token.ps1
```

### Step 4: Sign In
1. In the login screen, select **"Token"**.
2. Press <kbd>Ctrl</kbd> + <kbd>V</kbd> to paste the bearer token.
3. Click **"Sign In"**.
4. In the top dropdown, select namespace **`currency-platform`** or select **`All Namespaces`**.

---

## 6. Container Image Creation & Docker Hub Publishing

The project uses Google Jib configured in the root POM. Set your Docker credentials first:
```powershell
$env:DOCKER_USERNAME="your-dockerhub-username"
$env:DOCKER_PASSWORD="your-dockerhub-access-token"
```

### Common Commands Matrix
| Task | Maven Command | Benefits |
| :--- | :--- | :--- |
| **Concurrent Daemonless Push** | `mvn compile jib:build -DskipTests -T 1C` | **Fastest**: Bypasses fat JAR assembly; pushes directly to Docker Hub. |
| **Local Daemon Image Build** | `mvn clean install -Pdocker-local -DskipTests -T 1C` | Packages and stores images into local Docker Desktop cache. |
| **Push Lifecycle Profile** | `mvn clean install -Pdocker-push -DskipTests -T 1C` | Full build and push to registry using Maven profile. |
| **Push Existing Layers** | `mvn jib:build -DskipTests -T 1C` | Re-pushes without re-compiling or building JAR files. |
| **Single Service Build & Push**| `mvn compile jib:build -pl currency-exchange-service -am -DskipTests` | Independent build of only one target service. |

---

## 7. Scripts Reference Directory

All automation scripts are maintained in the [`scripts/`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts) directory:

| Script File | Purpose | Execution Command |
| :--- | :--- | :--- |
| [`deploy-k8s.ps1`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts/deploy-k8s.ps1) | Builds JARs, builds Docker images, and applies all K8s manifests in order | `.\scripts\deploy-k8s.ps1` |
| [`teardown-k8s.ps1`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts/teardown-k8s.ps1) | Safely tears down all K8s deployments, services, HPAs, and namespaces | `.\scripts\teardown-k8s.ps1` |
| [`get-dashboard-token.ps1`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts/get-dashboard-token.ps1) | Generates admin bearer token and copies it to Windows clipboard | `.\scripts\get-dashboard-token.ps1` |
| [`build-local-docker.ps1`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts/build-local-docker.ps1) | Spawns background PowerShell jobs to build all images concurrently | `.\scripts\build-local-docker.ps1` |
| [`build-and-push-docker.ps1`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts/build-and-push-docker.ps1) | Authenticates with Docker Hub and pushes multi-service container images | `.\scripts\build-and-push-docker.ps1` |
| [`run-local.ps1`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts/run-local.ps1) | Starts Java microservices sequentially as native background processes | `.\scripts\run-local.ps1` |
| [`stop-local.ps1`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/scripts/stop-local.ps1) | Terminates all running local Java microservice processes | `.\scripts\stop-local.ps1` |

---

## 8. Troubleshooting & FAQs

### Q1: Exchange or Conversion pods fail with `SchemaManagementException: missing table`?
* **Cause**: MySQL has restarted or wiped out its volume, and `application-prod.yaml` had `ddl-auto: validate`.
* **Fix**: Ensure `SPRING_JPA_HIBERNATE_DDL_AUTO=update` is set in [`k8s/01-secrets-and-config.yaml`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/k8s/01-secrets-and-config.yaml) and [`k8s/04-microservices.yaml`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/k8s/04-microservices.yaml).

### Q2: Kafka pod fails with `ImagePullBackOff`?
* **Cause**: `bitnami/kafka:3.7` was retired on Docker Hub.
* **Fix**: Verify [`k8s/03-infrastructure.yaml`](file:///C:/Users/amsid/projects/java_projects/currency-management-service/k8s/03-infrastructure.yaml) is configured with `apache/kafka:3.7.2` using KRaft mode.

### Q3: 401 Unauthorized when pushing images with Jib?
* **Cause**: Passing email address instead of Docker ID, or image prefix in `pom.xml` mismatching the user account.
* **Fix**: Set `$env:DOCKER_USERNAME="amsidhlokhande"` (username only, not email).
