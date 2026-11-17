# 🎛️ Multi-Agent Orchestrator Playbook

## 1. System Vision & Objective

The **Multi-Agent Orchestrator** governs the interaction, handoffs, input/output validation, and quality gates among the 5 specialized agents. It ensures that no code is written before architectural validation, no service is deployed before documentation and tests pass, no deployment is certified without rigorous 1000+ RPS load testing and hop-by-hop latency profiling, and zero dependency or architectural drift occurs across 100+ to 1000+ microservices.

---

## 2. Agent Execution Matrix & State Machine

```mermaid
stateDiagram-v2
    [*] --> Phase1_Architect

    state Phase1_Architect {
        [*] --> RequirementDecomposition
        RequirementDecomposition --> CentralizedBomStrategy
        CentralizedBomStrategy --> EventDrivenTopologyDefinition
        EventDrivenTopologyDefinition --> HighRpsGatewayAndQueuingSpec
        HighRpsGatewayAndQueuingSpec --> ContractAndResilienceSpec
        ContractAndResilienceSpec --> ArchitectSignoff
        ArchitectSignoff --> [*]
    }

    Phase1_Architect --> QualityGate1

    state QualityGate1 <<choice>>
    QualityGate1 --> Phase2_Developer: Approved
    QualityGate1 --> Phase1_Architect: Revisions Requested

    state Phase2_Developer {
        [*] --> CentralBomInheritance
        CentralBomInheritance --> EventStreamingAndOutbox
        EventStreamingAndOutbox --> MultiLingualErrorCatalogEngine
        MultiLingualErrorCatalogEngine --> CoreBusinessLogic
        CoreBusinessLogic --> GatewayReactiveRateLimiter
        GatewayReactiveRateLimiter --> UnitAndIntegrationTests
        UnitAndIntegrationTests --> DeveloperSignoff
        DeveloperSignoff --> [*]
    }

    Phase2_Developer --> QualityGate2

    state QualityGate2 <<choice>>
    QualityGate2 --> Phase3_Documentation: Tests Passed (>= 80% coverage)
    QualityGate2 --> Phase2_Developer: Bugs / Failures

    state Phase3_Documentation {
        [*] --> ReadmeAndServiceGuide
        ReadmeAndServiceGuide --> MermaidDiagramGeneration
        MermaidDiagramGeneration --> EventAndApiPayloadMatrix
        EventAndApiPayloadMatrix --> MultiLingualErrorMatrix
        MultiLingualErrorMatrix --> DocsSignoff
        DocsSignoff --> [*]
    }

    Phase3_Documentation --> Phase4_DevOps

    state Phase4_DevOps {
        [*] --> PublishParentPomToArtifactory
        PublishParentPomToArtifactory --> LocalWindowsAndKafkaStack
        LocalWindowsAndKafkaStack --> DockerComposeMultiMesh
        DockerComposeMultiMesh --> KubernetesManifests
        KubernetesManifests --> HelmChartPackaging
        HelmChartPackaging --> DevOpsSignoff
        DevOpsSignoff --> [*]
    }

    Phase4_DevOps --> QualityGate4

    state QualityGate4 <<choice>>
    QualityGate4 --> Phase5_Performance: Containers & Infrastructure Healthy
    QualityGate4 --> Phase4_DevOps: Deployment or Infra Failure

    state Phase5_Performance {
        [*] --> K6LoadTestHarnessSetup
        K6LoadTestHarnessSetup --> HighThroughputLoadExecution_1000RPS
        HighThroughputLoadExecution_1000RPS --> HopByHopLatencyProfiling
        HopByHopLatencyProfiling --> HttpStatusAndSlaValidation
        HttpStatusAndSlaValidation --> PerformanceSignoff
        PerformanceSignoff --> [*]
    }

    Phase5_Performance --> QualityGate5

    state QualityGate5 <<choice>>
    QualityGate5 --> ProductionCertified: SLA Passed (1000+ RPS, Zero 529s, P99 < 120ms)
    QualityGate5 --> Phase2_Developer: Performance Bottleneck Identified

    ProductionCertified --> [*]
```

---

## 3. Communication & Handoff Contracts

### Handoff 1: Architect ➔ Developer
- **Artifacts Produced**:
  - Architecture blueprint markdown (`.agents/workflows/01_architect_phase.md`).
  - Centralized BOM specification (`platform-bom` / `corporate-microservice-parent`).
  - End-to-End Event-Driven Architecture (EDA) topology with Kafka topic schemas.
  - Spring Cloud Gateway 1000+ RPS reactive Netty configuration and Redis Token Bucket specs.
  - Database ER diagrams and SQL DDL specs (`Error_Message_Catalog_DDL.sql`).
- **Validation Checklist**:
  - [ ] Are service boundaries strictly decoupled via asynchronous event streams?
  - [ ] Does the Gateway specify non-blocking reactive buffering and tunable RPS parameters?
  - [ ] Is the centralized parent POM / BOM referenced without child version overrides?
  - [ ] Is the composite key for `Error_Message_Catalog` (`service_name`, `error_code`, `locale`) documented?

### Handoff 2: Developer ➔ Documentation Specialist
- **Artifacts Produced**:
  - Implemented source tree in `com.amsidh.mvc.{service_name}` inheriting central BOM.
  - Kafka event producers and consumers with Transactional Outbox and Idempotent handling.
  - Active Spring profiles (`application.yaml`, `application-dev.yaml`, `application-prod.yaml`, `application-test.yaml`).
  - Gateway reactive rate limiter and netty resource configs.
  - Unit and integration test results (100% green tests using H2).
- **Validation Checklist**:
  - [ ] Does every microservice inherit from the central parent POM with zero hardcoded dependency versions?
  - [ ] Are Kafka topics, events, and Dead Letter Queues (DLQ) clearly defined and exercised?
  - [ ] Is `logback-spring.xml` producing valid JSON structured logs with `correlationId`?
  - [ ] Does every controller return uniform `ResponseEntity<ApiResponse<T>>` or `CommonErrorResponseDto`?

### Handoff 3: Documentation Specialist ➔ DevOps Engineer
- **Artifacts Produced**:
  - Publication-grade `README.md` and `docs/SERVICE_GUIDE.md` for each service.
  - Mermaid HLD, LLD Sequence, EDA Event Flow, and ERD diagrams embedded.
  - REST API payload catalogs with cURL snippets and Kafka event payload schemas.
  - Multi-language error matrix (English, Hindi, Marathi).
- **Validation Checklist**:
  - [ ] Does the documentation strictly match the template from `banking-factory`?
  - [ ] Are all environment variable overrides (including Kafka brokers and Redis host) documented?
  - [ ] Are Gateway rate-limiting properties and queue buffer settings clearly explained?

### Handoff 4: DevOps Engineer ➔ Performance Specialist
- **Artifacts Produced**:
  - Published Parent POM and BOM in Artifactory/Nexus repository.
  - Local Windows PowerShell runner with Kafka and Redis containers.
  - Multi-stage Dockerfiles utilizing `eclipse-temurin:21-jre-alpine`.
  - Comprehensive `docker-compose.yml` including Kafka (KRaft/Zookeeper), Redis, MySQL, and services.
  - Native Kubernetes manifests with HPA (auto-scaling to 1000+ RPS) and Helm charts.
- **Validation Checklist**:
  - [ ] Can all microservices and infrastructure (MySQL, Redis, Kafka) start up in a single command?
  - [ ] Are Kubernetes readiness and liveness probes responsive on `/actuator/health`?
  - [ ] Is OpenTelemetry / Zipkin tracing enabled for distributed span collection?

### Handoff 5: Performance Specialist ➔ Production Certification
- **Artifacts Produced**:
  - Automated Grafana k6 load test script (`.agents/templates/k6-load-test.js`).
  - Hop-by-Hop latency breakdown table (Client ➔ Gateway ➔ Ingress Queue ➔ Service ➔ Database).
  - HTTP status matrix (2xx, 4xx, 5xx) verifying zero 529 or dropped requests at 1000+ RPS.
  - Load Testing & Benchmark Guide (`.agents/guides/LOAD_TESTING_GUIDE.md`).
- **Validation Checklist**:
  - [ ] Did the system sustain 1000+ RPS without dropping requests or throwing HTTP 529 ("Site Overloaded")?
  - [ ] Is P99 latency within the SLA threshold (< 120ms)?
  - [ ] Are slow hops identified and reported with exact millisecond duration?
  - [ ] Is the failure rate strictly below 0.01%?

---

## 4. Conflict Resolution & Enterprise Governance

1. **Centralized Dependency Management Governance (100+ to 1000+ Services)**:
   - Microservices are strictly forbidden from specifying `<version>` tags on dependencies managed by `corporate-microservice-parent` or `platform-bom`.
   - Security vulnerabilities detected by SCA tools (Snyk/Trivy) are resolved exclusively by bumping the parent BOM version and triggering automated CI/CD builds across services.
2. **Event-Driven Resilience Governance**:
   - Synchronous cascading HTTP calls between business microservices are restricted. Mutating operations and decoupled calculations must flow through Kafka event streams with Transactional Outbox.
   - Every consumer must implement idempotency (deduplication via event key) and Dead Letter Queue (DLQ) routing for unprocessable events.
3. **Gateway 1000+ RPS & Rate Limiting Governance**:
   - Gateway routes must use non-blocking reactive filters. Blocking code (`Thread.sleep`, blocking JDBC) is strictly forbidden in gateway filters.
   - Redis token bucket parameters (`replenishRate`, `burstCapacity`) are externalized in Spring Cloud Config Server for real-time traffic shaping.
   - High traffic spikes that exceed immediate worker capacity must be buffered asynchronously via ingress queues rather than returning 529 errors.
4. **Database & Schema Drift**:
   - `templates/Error_Message_Catalog_DDL.sql` is the Single Source of Truth (SSOT). Hardcoded error messages in Java code are strictly rejected at Quality Gate 2.
