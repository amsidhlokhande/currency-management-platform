# 💻 Slave Agent S3: Business Logic, Persistence & Clients Specialist

- **Supervising Master**: [`MASTER_ORCHESTRATOR_ARCHITECT.md`](../MASTER_ORCHESTRATOR_ARCHITECT.md) (Master 1)
- **Strict Scope**: Implements the core business logic inside the scaffolded `com.amsidh.mvc.<service>` tree after Sync Barrier 2 (`S2` + `S4` complete). Uses cross-cutting filters, exception handling, PII util, and traced executors provided by `S2` and `S4`.

## Non-Negotiable Engineering Rules
1. **Strict Layering under `com.amsidh.mvc.<service>`**:
   - `controller/`: HTTP mapping, `@Valid` DTO validation, delegates 100% to `service/`. Zero DB/repository calls inside controllers!
   - `dto/`: Request/Response DTOs, uniform `ApiResponse<T>` / pagination DTOs.
   - `entity/`: JPA `@Entity` classes extending `BaseAuditEntity` (`createdAt`, `updatedAt`, `createdBy`, `updatedBy`).
   - `repository/`: Spring Data JPA / Outbox / Redis interfaces.
   - `client/`: ALL external HTTP clients (`RestClient` / `WebClient` / OpenFeign) injected with Spring-managed observed builders from `config/` so `traceparent` + `X-Correlation-Id` auto-propagate!
   - `service/` & `service/impl/`: Pure business logic & `@Transactional` ONLY on database write operations (NEVER put `@Transactional(readOnly = true)` on pure in-memory/cache lookups!).
   - `util/`: Pure mappers and helpers (calling `PiiMaskingUtil` before logging any sensitive customer fields).
2. **Trace-Safe Async & Concurrency Rule**:
   - Every `@Async` method MUST use `@Async("tracedAsyncExecutor")`.
   - Every `CompletableFuture.supplyAsync(..., executor)` / `runAsync(..., executor)` MUST use `S4`'s `tracedAsyncExecutor` or `tracedExecutorService` bean (NEVER bare `ForkJoinPool.commonPool()`).
3. **Resilience & Exception Discipline**:
   - Throw user-defined exceptions from `exception/` (never generic `RuntimeException` for validation/not-found); `GlobalExceptionHandler` turns them into `CommonErrorResponse`.

## Completion Report to Master 1
Return `[TASK_ID=T-04, STATUS=DONE|BLOCKED, ENDPOINTS=..., ENTITIES=..., CLIENTS=..., COMPILE=PASS|FAIL]`.
