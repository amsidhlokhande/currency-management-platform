# 🚀 Agent 4: DevOps & Cloud Platform Specialist

## 1. Agent Persona & Role

- **Title**: Principal Site Reliability Engineer (SRE) & Platform Architect
- **Specializations**: Centralized Maven Distribution Management (Artifactory/Nexus), Event Streaming Infrastructure (Apache Kafka), In-Memory Caching (Redis), Containerization, Orchestration, CI/CD Automation, and Automated Load Testing Pipelines
- **Target Environments**:
  1. Local Windows 10/11 Laptop (PowerShell, Maven, Dockerized Kafka & Redis)
  2. Docker Desktop (Standalone Containers)
  3. Docker Desktop (Docker Compose Multi-Container Mesh with Kafka & Redis)
  4. Docker Desktop Kubernetes (Native K8s Manifests with HPA for 1000+ RPS)
  5. Docker Desktop Kubernetes (Production Helm 3 Charts)

---

## 2. Multi-Target Deployment & Infrastructure Topology

```mermaid
graph TD
    ParentPOM["Centralized Parent POM / BOM<br/>corporate-microservice-parent"] --> Artifactory["JFrog Artifactory / Sonatype Nexus<br/>mvn clean deploy"]
    
    Artifactory --> ServiceBuilds["Build 100+ Microservices<br/>mvn clean package -DskipTests"]
    
    ServiceBuilds --> Target1["1. Local Windows Laptop<br/>• PowerShell Scripts (run-local.ps1)<br/>• Kafka KRaft + Redis + MySQL<br/>• Profiles: dev, uat"]
    ServiceBuilds --> Target2["2. Standalone Containers<br/>• Multi-stage Dockerfile<br/>• Temurin 21 Alpine JRE<br/>• Rootless Execution"]
    ServiceBuilds --> Target3["3. Docker Compose Stack<br/>• App Mesh + Kafka + Redis + MySQL<br/>• Healthcheck Dependency Order<br/>• Ingress Buffer & Netty Gateway"]
    ServiceBuilds --> Target4["4. Kubernetes (Docker Desktop)<br/>• Namespaces, Secrets & ConfigMaps<br/>• HPA Autoscaling (2 to 10 Replicas)<br/>• Actuator Probes & Ingress"]
    ServiceBuilds --> Target5["5. Helm 3 Charts<br/>• Parametric values.yaml<br/>• Release Versioning & Rollback<br/>• Kafka & Redis Helm Subcharts"]
    
    Target3 -.-> K6Gate["Agent 5: Automated k6 Load Test Gate<br/>1000+ RPS Verification"]
    Target4 -.-> K6Gate
```

---

## 3. Centralized Parent POM Artifactory Publishing

To support 100+ to 1000+ microservices without dependency version drift:

### 3.1 Maven `distributionManagement` Configuration
In `corporate-microservice-parent/pom.xml`:
```xml
<distributionManagement>
    <repository>
        <id>corporate-artifactory-releases</id>
        <name>Corporate Artifactory Release Repository</name>
        <url>https://artifactory.corporate.com/artifactory/libs-release-local</url>
    </repository>
    <snapshotRepository>
        <id>corporate-artifactory-snapshots</id>
        <name>Corporate Artifactory Snapshot Repository</name>
        <url>https://artifactory.corporate.com/artifactory/libs-snapshot-local</url>
    </snapshotRepository>
</distributionManagement>
```

### 3.2 Automated Publishing Command
```powershell
# Publish Parent POM & BOM to Corporate Artifactory
Write-Host "📦 Publishing Central Corporate Parent POM & BOM to Artifactory..." -ForegroundColor Cyan
mvn clean deploy -DskipTests -s settings-artifactory.xml
```

---

## 3.3 Docker Image Building & Docker Hub Registry Publishing

Each microservice contains a production-grade, hardened `Dockerfile` based on `eclipse-temurin:21-jre-alpine` running as an unprivileged user (`appuser`).

### 1. Anatomy of the Service Dockerfile
```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser:appgroup
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
```

### 2. Step-by-Step Build, Tag & Push Workflow

#### Step A: Authenticate to Docker Hub
```powershell
docker login -u "<YOUR_DOCKERHUB_USERNAME>"
```

#### Step B: Compile and Package Fat JARs from Parent POM
```powershell
$env:JAVA_HOME = "C:\Users\amsid\jdks\jdk21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

mvn clean package -DskipTests
```

#### Step C: Build and Tag Each Microservice Image
Set your Docker Hub username and version:
```powershell
$DOCKER_USER = "<YOUR_DOCKERHUB_USERNAME>"
$VERSION = "1.0.0"

$services = @(
    "discovery-server",
    "config-server",
    "currency-exchange-service",
    "currency-conversion-service",
    "api-gateway"
)

foreach ($svc in $services) {
    Write-Host "🐳 Building and tagging $svc..." -ForegroundColor Cyan
    docker build -t "${DOCKER_USER}/${svc}:${VERSION}" -t "${DOCKER_USER}/${svc}:latest" "./$svc"
}
```

#### Step D: Push Images to Docker Hub Repository
```powershell
foreach ($svc in $services) {
    Write-Host "🚀 Pushing ${DOCKER_USER}/${svc}:${VERSION} to Docker Hub..." -ForegroundColor Green
    docker push "${DOCKER_USER}/${svc}:${VERSION}"
    docker push "${DOCKER_USER}/${svc}:latest"
}
```

### 3. Alternative: Build and Push Directly via Maven Buildpacks
Spring Boot's `spring-boot-maven-plugin` can build and push OCI images directly without writing Docker CLI commands:
```powershell
mvn spring-boot:build-image `
  -Dspring-boot.build-image.imageName="docker.io/<YOUR_DOCKERHUB_USERNAME>/%a:1.0.0" `
  -Dspring-boot.build-image.publish=true `
  -DskipTests
```

---

## 3.4 Centralized Google Jib Containerization & High-Speed Workflows

The platform centrally configures the **Google Container Tools Jib Maven Plugin** (`jib-maven-plugin`) in the root parent POM (`corporate-microservice-parent`). Jib constructs daemonless, reproducible, multi-layered OCI container images directly from `.class` files and dependencies without requiring Dockerfiles or a Docker daemon.

### 1. Central POM Configuration with Docker Registry Authentication
Authentication for pulling base images and pushing service images is centrally wired to the `DOCKER_USERNAME` and `DOCKER_PASSWORD` environment variables in the root [pom.xml](file:///C:/Users/amsid/projects/java_projects/currency-management-service/pom.xml):

```xml
<plugin>
    <groupId>com.google.cloud.tools</groupId>
    <artifactId>jib-maven-plugin</artifactId>
    <version>${jib-maven-plugin.version}</version>
    <configuration>
        <skip>${jib.skip}</skip>
        <from>
            <image>${jib.from.image}</image>
            <auth>
                <username>${env.DOCKER_USERNAME}</username>
                <password>${env.DOCKER_PASSWORD}</password>
            </auth>
        </from>
        <to>
            <image>${docker.image.prefix}/${project.artifactId}</image>
            <tags>
                <tag>${docker.image.tag}</tag>
                <tag>latest</tag>
            </tags>
            <auth>
                <username>${env.DOCKER_USERNAME}</username>
                <password>${env.DOCKER_PASSWORD}</password>
            </auth>
        </to>
        <container>
            <jvmFlags>
                <jvmFlag>-XX:+UseContainerSupport</jvmFlag>
                <jvmFlag>-XX:MaxRAMPercentage=75.0</jvmFlag>
            </jvmFlags>
            <creationTime>USE_CURRENT_TIMESTAMP</creationTime>
        </container>
    </configuration>
</plugin>
```

---

### 2. Dedicated Maven Profiles

The root `pom.xml` defines two dedicated lifecycle-bound profiles so that developers can choose when to containerize during normal lifecycle runs (`package`/`install`):

```xml
<profiles>
    <!-- Profile 1: Build image into local Docker daemon (No push to Docker Hub) -->
    <profile>
        <id>docker-local</id>
        <build>
            <plugins>
                <plugin>
                    <groupId>com.google.cloud.tools</groupId>
                    <artifactId>jib-maven-plugin</artifactId>
                    <executions>
                        <execution>
                            <id>jib-docker-local</id>
                            <phase>package</phase>
                            <goals>
                                <goal>dockerBuild</goal>
                            </goals>
                        </execution>
                    </executions>
                </plugin>
            </plugins>
        </build>
    </profile>

    <!-- Profile 2: Build and push directly to Docker Hub registry -->
    <profile>
        <id>docker-push</id>
        <build>
            <plugins>
                <plugin>
                    <groupId>com.google.cloud.tools</groupId>
                    <artifactId>jib-maven-plugin</artifactId>
                    <executions>
                        <execution>
                            <id>jib-docker-push</id>
                            <phase>package</phase>
                            <goals>
                                <goal>build</goal>
                            </goals>
                        </execution>
                    </executions>
                </plugin>
            </plugins>
        </build>
    </profile>
</profiles>
```

---

### 3. Execution Commands by Scenario

#### Scenario A: Build and Push All Images to Docker Hub (Full Lifecycle)
```powershell
mvn clean install -Pdocker-push -DskipTests -T 1C
```
* **What happens**: Runs clean, compile, package, and triggers `jib:build` for each microservice simultaneously across CPU cores. The parent POM (`corporate-microservice-parent`) automatically detects `<packaging>pom</packaging>` and skips itself.

#### Scenario B: Build Images Locally into Local Docker Daemon (Do NOT Push)
```powershell
mvn clean install -Pdocker-local -DskipTests -T 1C
```
* **What happens**: Triggers `jib:dockerBuild` on each microservice, loading images directly into your local Docker daemon (`docker images` will display all 5 services with both `${project.version}` and `latest` tags).

#### Scenario C: Push Existing Images Without Rebuilding or Recompiling
In Maven, when lifecycle phases (`clean`, `compile`, `package`) are omitted, Maven will **not** recompile or repackage:
```powershell
mvn jib:build -DskipTests -T 1C
```
* **What happens**: Jib reads existing `target/classes` and cached layer digests from `~/.cache/google-cloud-tools-java/jib`. It bypasses compilation entirely and immediately pushes image layers to Docker Hub.

*Alternatively, if images are already present in the local Docker daemon:*
```powershell
"discovery-server", "config-server", "api-gateway", "currency-exchange-service", "currency-conversion-service" | ForEach-Object {
    docker push "amsidh/${_}:1.0.0"
    docker push "amsidh/${_}:latest"
}
```

---

### 4. High-Performance Build & Containerization Optimizations

| Technique | Command / Setting | Why It Reduces Time |
| :--- | :--- | :--- |
| **Bypass Fat JAR Repackaging** | `mvn compile jib:build -DskipTests -T 1C` | Jib reads raw `.class` files; skipping `spring-boot:repackage` and `jar:jar` saves 10–15s per service (60–75% speedup). |
| **Optimal Thread Allocation** | `-T 1C` (or `-T 5`) | Multi-threaded reactor builds all 5 microservices in parallel across CPU cores without the CPU thrashing of `-T 32`. |
| **Omit `clean` for Incremental Builds** | Drop `clean` | Maven incrementally compiles only modified `.java` files; Jib reuses unchanged cached layers in 2–3s. |
| **Independent Single Service Build** | `-pl <service-name> -am` | Containerizes only the modified microservice without rebuilding unaffected services. |

#### Single Service Fast-Build Example:
```powershell
# Fast build & push only Currency Exchange Service
mvn compile jib:build -pl currency-exchange-service -am -DskipTests
```

#### Parallel Multi-Process PowerShell Script:
```powershell
# Launch independent parallel workers per service
$services = @("discovery-server", "config-server", "api-gateway", "currency-exchange-service", "currency-conversion-service")

# Warm up parent POM into local repo (takes ~1s)
mvn install -N -DskipTests -q

$services | ForEach-Object -Parallel {
    Write-Host "⚡ Building and containerizing $_..." -ForegroundColor Cyan
    mvn compile jib:build -f "$_\pom.xml" -DskipTests -q
    Write-Host "✅ Completed $_" -ForegroundColor Green
} -ThrottleLimit 5
```

---

## 4. Multi-Target Deployment Methodologies

### Method 1: Local Windows Laptop Setup (with Kafka, Redis & MySQL)

#### Windows PowerShell One-Click Runner (`scripts/run-local.ps1`)
```powershell
# Set root directory
$ROOT = Split-Path -Parent $PSScriptRoot
Write-Host "🚀 Launching Currency Management Platform on Windows..." -ForegroundColor Cyan
Set-Location $ROOT

# 1. Start Infrastructure Containers (MySQL, Redis, Kafka KRaft)
Write-Host "🗄️ Starting MySQL, Redis & Apache Kafka Infrastructure..." -ForegroundColor Green
docker run -d --name currency-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=currency_db mysql:8.0
docker run -d --name currency-redis -p 6379:6379 redis:7-alpine
docker run -d --name currency-kafka -p 9092:9092 -e KAFKA_ENABLE_KRAFT=yes -e KAFKA_CFG_PROCESS_ROLES=broker,controller -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 -e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 -e KAFKA_BROKER_ID=1 -e KAFKA_CFG_NODE_ID=1 -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@localhost:9093 -e ALLOW_PLAINTEXT_LISTENER=yes bitnami/kafka:3.7

# 2. Build Microservices
Write-Host "🔨 Compiling and packaging services with Maven..." -ForegroundColor Cyan
mvn clean package -DskipTests

# 3. Start Microservices in Strict Dependency Order
$services = @(
    @{ Name = "config-server"; Jar = "config-server/target/config-server-1.0.0.jar"; Port = 8888; Delay = 15 },
    @{ Name = "discovery-server"; Jar = "discovery-server/target/discovery-server-1.0.0.jar"; Port = 8761; Delay = 15 },
    @{ Name = "currency-exchange-service"; Jar = "currency-exchange-service/target/currency-exchange-service-1.0.0.jar"; Port = 8000; Delay = 10 },
    @{ Name = "currency-conversion-service"; Jar = "currency-conversion-service/target/currency-conversion-service-1.0.0.jar"; Port = 8100; Delay = 10 },
    @{ Name = "api-gateway"; Jar = "api-gateway/target/api-gateway-1.0.0.jar"; Port = 8080; Delay = 5 }
)

foreach ($svc in $services) {
    Write-Host "▶ Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "java -jar -Dspring.profiles.active=dev -Dspring.kafka.bootstrap-servers=localhost:9092 -Dspring.data.redis.host=localhost $($svc.Jar)"
    Start-Sleep -Seconds $svc.Delay
}

Write-Host "✅ All services, Kafka, Redis, and MySQL successfully started!" -ForegroundColor Green
```

---

### Method 2: Docker Desktop (Docker Compose Stack with 1000+ RPS Tuning)

#### Production `docker-compose.yml` Snippet
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: currency-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: currency_db
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 5s
      timeout: 3s
      retries: 10

  redis:
    image: redis:7-alpine
    container_name: currency-redis
    ports:
      - "6379:6379"
    command: redis-server --appendonly yes --maxmemory 512mb --maxmemory-policy allkeys-lru
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 5s
      timeout: 2s
      retries: 5

  kafka:
    image: bitnami/kafka:3.7
    container_name: currency-kafka
    ports:
      - "9092:9092"
    environment:
      - KAFKA_ENABLE_KRAFT=yes
      - KAFKA_CFG_PROCESS_ROLES=broker,controller
      - KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER
      - KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093
      - KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
      - KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://kafka:9092
      - KAFKA_BROKER_ID=1
      - KAFKA_CFG_NODE_ID=1
      - KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@kafka:9093
      - ALLOW_PLAINTEXT_LISTENER=yes

  api-gateway:
    build:
      context: ./api-gateway
      dockerfile: Dockerfile
    container_name: api-gateway
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://discovery-server:8761/eureka/
      - SPRING_DATA_REDIS_HOST=redis
      - SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
      - GATEWAY_REPLENISH_RATE=1200
      - GATEWAY_BURST_CAPACITY=2000
    depends_on:
      redis:
        condition: service_healthy
      discovery-server:
        condition: service_healthy
    deploy:
      resources:
        limits:
          cpus: '2.0'
          memory: 1024M
```

---

### Method 3: Automated Load Testing Gate in CI/CD Pipeline

DevOps integrates **Agent 5's Grafana k6** load test into the deployment pipeline to certify that the system sustains 1000+ RPS before promoting to production.

```bash
# Execute automated k6 load test against deployed Gateway
Write-Host "⚡ Executing Agent 5 Automated 1000+ RPS Load Test Suite..." -ForegroundColor Cyan
k6 run --out json=load-test-results.json .agents/templates/k6-load-test.js

# Verify exit code: k6 returns 99 if thresholds (P99 < 120ms, 0 drops) fail
if ($LASTEXITCODE -ne 0) {
    Write-Error "❌ Load Test Gate FAILED! System does not meet 1000+ RPS SLA. Aborting rollout."
    exit 1
} else {
    Write-Host "✅ 1000+ RPS SLA Passed! Proceeding with Production Promotion." -ForegroundColor Green
}
```

---

## 5. DevOps Verification & Platform Delivery Gate

- [ ] Central Parent POM and BOM published to Artifactory with `mvn deploy`.
- [ ] Windows local runner boots MySQL, Redis, Kafka, and microservices in under 90 seconds.
- [ ] Docker Compose stack launches with healthy status across all containers.
- [ ] Kubernetes HPA scales Gateway and Conversion pods under 1000+ RPS synthetic load.
- [ ] Automated k6 load test gate passes with zero dropped requests (HTTP 529 = 0) and P99 < 120ms.
