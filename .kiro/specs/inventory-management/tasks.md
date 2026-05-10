# Tasks: Inventory Management Service

## Task 1: Add Required Dependencies to pom.xml

Update `pom.xml` to add all missing dependencies needed for the inventory service.

**Changes:**
- Add `software.amazon.awssdk:sqs` (version `2.25.x`)
- Add `springdoc-openapi-starter-webmvc-ui` (version `2.5.0`)
- Add `org.mapstruct:mapstruct` (version `1.5.5.Final`)
- Add `org.mapstruct:mapstruct-processor` to the compiler annotation processor paths
- Add `org.testcontainers:junit-jupiter`, `org.testcontainers:postgresql`, `org.testcontainers:localstack` (test scope, managed by Spring Boot BOM)
- Add `com.fasterxml.jackson.core:jackson-databind` (already transitive, but confirm it is available)

**Acceptance criteria:**
- `mvn compile` succeeds with no errors after changes.

---

## Task 2: Create JPA Entities

Create the two JPA entities that back the inventory data model.

**Files to create:**
- `src/main/java/com/hexaware/inventory/entity/InventoryItem.java`
- `src/main/java/com/hexaware/inventory/entity/StockReservation.java`
- `src/main/java/com/hexaware/inventory/entity/ReservationStatus.java` (enum: `ACTIVE`, `RELEASED`)

**Requirements:**
- `InventoryItem`: fields `id`, `productId` (unique), `quantityOnHand`, `quantityReserved`, `lastUpdatedAt` (Instant), `version` (`@Version`). Derived getter `getQuantityAvailable()`.
- `StockReservation`: fields `id`, `productId`, `orderId`, `quantity`, `status` (enum), `createdAt`. Unique constraint on `(productId, orderId)`.
- Use `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Getter`, `@Setter` from Lombok.
- Use constructor injection pattern (no `@Autowired` on fields).

**Acceptance criteria:**
- `mvn compile` succeeds.
- Hibernate DDL generates the correct tables (verify via `spring.jpa.show-sql=true` on startup).

---

## Task 3: Create Repositories

Create Spring Data JPA repository interfaces.

**Files to create:**
- `src/main/java/com/hexaware/inventory/repository/InventoryRepository.java`
- `src/main/java/com/hexaware/inventory/repository/StockReservationRepository.java`

**Requirements:**
- `InventoryRepository extends JpaRepository<InventoryItem, Long>`:
  - `Optional<InventoryItem> findByProductId(String productId)`
  - `boolean existsByProductId(String productId)`
- `StockReservationRepository extends JpaRepository<StockReservation, Long>`:
  - `boolean existsByProductIdAndOrderId(String productId, String orderId)`

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 4: Create DTOs

Create all request and response DTO classes.

**Files to create:**
- `src/main/java/com/hexaware/inventory/dto/request/CreateReservationRequest.java`
- `src/main/java/com/hexaware/inventory/dto/request/BulkStockUpdateRequest.java`
- `src/main/java/com/hexaware/inventory/dto/request/StockUpdateEntry.java`
- `src/main/java/com/hexaware/inventory/dto/response/InventoryResponse.java`
- `src/main/java/com/hexaware/inventory/dto/response/ReservationResponse.java`
- `src/main/java/com/hexaware/inventory/dto/response/BulkStockUpdateResponse.java`

**Requirements:**
- `CreateReservationRequest`: `productId` (`@NotBlank`), `orderId` (`@NotBlank`), `quantity` (`@Min(1)`).
- `StockUpdateEntry`: `productId` (`@NotBlank`), `quantityToAdd` (`@Min(1)`).
- `BulkStockUpdateRequest`: `List<@Valid StockUpdateEntry> items` (`@NotEmpty`).
- `InventoryResponse`: `productId`, `quantityOnHand`, `quantityReserved`, `quantityAvailable`, `lastUpdatedAt`.
- `ReservationResponse`: `reservationId`, `productId`, `orderId`, `quantity`, `status`, `createdAt`.
- `BulkStockUpdateResponse`: `List<InventoryResponse> updatedItems`.
- Use Java records or Lombok `@Value` / `@Builder` as appropriate.

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 5: Create Custom Exceptions

Create all domain-specific exception classes.

**Files to create:**
- `src/main/java/com/hexaware/inventory/exception/InsufficientStockException.java`
- `src/main/java/com/hexaware/inventory/exception/InventoryNotFoundException.java`
- `src/main/java/com/hexaware/inventory/exception/ReservationNotFoundException.java`
- `src/main/java/com/hexaware/inventory/exception/ReservationAlreadyReleasedException.java`
- `src/main/java/com/hexaware/inventory/exception/DuplicateReservationException.java`

**Requirements:**
- All extend `RuntimeException`.
- Each takes a `String message` constructor argument.

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 6: Create SQS Event Types and Publisher

Create the event record, enum, SQS configuration, and publisher service.

**Files to create:**
- `src/main/java/com/hexaware/inventory/event/EventType.java` (enum)
- `src/main/java/com/hexaware/inventory/event/InventoryChangedEvent.java` (Java record)
- `src/main/java/com/hexaware/inventory/config/SqsConfig.java`
- `src/main/java/com/hexaware/inventory/service/SqsPublisherService.java`

**Requirements:**
- `EventType`: `RESERVATION_CREATED`, `RESERVATION_RELEASED`, `STOCK_UPDATED`.
- `InventoryChangedEvent` record: `eventId` (String/UUID), `productId`, `quantityOnHand`, `quantityReserved`, `quantityAvailable`, `eventType`, `occurredAt` (Instant).
- `SqsConfig`: creates `SqsAsyncClient` bean; reads `aws.sqs.region` and endpoint override from properties (to support LocalStack in tests).
- `SqsPublisherService`:
  - Injected with `SqsAsyncClient` and `ObjectMapper` via constructor.
  - `publish(InventoryChangedEvent event)` method: serialise to JSON, call `sqsAsyncClient.sendMessage(...)`.
  - On any exception: log at `ERROR` level, do not rethrow.
  - Queue URL injected from `${aws.sqs.inventory-events-queue-url}`.
- Add required properties to `application.properties`.

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 7: Create MapStruct Mapper

Create the MapStruct mapper for converting entities to response DTOs.

**Files to create:**
- `src/main/java/com/hexaware/inventory/mapper/InventoryMapper.java`

**Requirements:**
- `@Mapper(componentModel = "spring")`.
- `InventoryResponse toResponse(InventoryItem item)` — map `id` to `reservationId` is not needed here; map all fields including derived `quantityAvailable`.
- `ReservationResponse toResponse(StockReservation reservation)` — map `id` to `reservationId`.
- `List<InventoryResponse> toResponseList(List<InventoryItem> items)`.

**Acceptance criteria:**
- `mvn compile` succeeds with MapStruct generating the implementation.

---

## Task 8: Create InventoryService

Implement the service for stock queries and bulk updates.

**File to create:**
- `src/main/java/com/hexaware/inventory/service/InventoryService.java`

**Requirements:**
- Constructor-injected: `InventoryRepository`, `InventoryMapper`, `SqsPublisherService`.
- `InventoryResponse getByProductId(String productId)`: load or throw `InventoryNotFoundException`.
- `Page<InventoryResponse> getAll(Pageable pageable)`: return paginated results.
- `BulkStockUpdateResponse bulkUpdate(BulkStockUpdateRequest request)`: transactional, load-or-create each item, add `quantityToAdd` to `quantityOnHand`, save, publish event per item, return updated responses.
- Use `@Transactional` on write methods.
- Use `@Slf4j` for logging.

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 9: Create ReservationService

Implement the service for creating and releasing reservations.

**File to create:**
- `src/main/java/com/hexaware/inventory/service/ReservationService.java`

**Requirements:**
- Constructor-injected: `InventoryRepository`, `StockReservationRepository`, `InventoryMapper`, `SqsPublisherService`.
- `ReservationResponse reserve(CreateReservationRequest request)`:
  - Load `InventoryItem` or throw `InventoryNotFoundException`.
  - Check `quantityAvailable >= quantity` or throw `InsufficientStockException`.
  - Increment `quantityReserved`, update `lastUpdatedAt`.
  - Save item, persist new `StockReservation` (status `ACTIVE`).
  - Publish `RESERVATION_CREATED` event.
  - Return `ReservationResponse`.
- `ReservationResponse release(Long reservationId)`:
  - Load reservation or throw `ReservationNotFoundException`.
  - Check `status == ACTIVE` or throw `ReservationAlreadyReleasedException`.
  - Load `InventoryItem`, decrement `quantityReserved`, update `lastUpdatedAt`.
  - Save item, set reservation `status = RELEASED`, save.
  - Publish `RESERVATION_RELEASED` event.
  - Return `ReservationResponse`.
- Both methods `@Transactional`.
- Use `@Slf4j`.

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 10: Create REST Controllers

Implement the three REST controllers.

**Files to create:**
- `src/main/java/com/hexaware/inventory/controller/InventoryController.java`
- `src/main/java/com/hexaware/inventory/controller/ReservationController.java`
- `src/main/java/com/hexaware/inventory/controller/StockUpdateController.java`

**Requirements:**

`InventoryController` (`/api/v1/inventories`):
- `GET /{productId}` → `200 OK` with `InventoryResponse`
- `GET /` → `200 OK` with `Page<InventoryResponse>` (supports `?page=0&size=20&sort=lastUpdatedAt,desc`)

`ReservationController` (`/api/v1/stock-reservations`):
- `POST /` → `201 Created` with `ReservationResponse` + `Location` header (`/api/v1/stock-reservations/{id}`)
- `DELETE /{reservationId}` → `200 OK` with `ReservationResponse` (returns released reservation details)

`StockUpdateController` (`/api/v1/inventories`):
- `POST /bulk-update` → `200 OK` with `BulkStockUpdateResponse`

Note: `InventoryController` and `StockUpdateController` share the `/api/v1/inventories` base path — they can be merged into one controller or kept separate with the same `@RequestMapping`.

**Requirements (all controllers):**
- `@RequiredArgsConstructor` (constructor injection).
- No business logic — delegate entirely to services.
- `@Valid` on all request bodies.
- Add `@Operation` and `@Tag` annotations for OpenAPI docs.

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 11: Update GlobalExceptionHandler

Extend the existing `GlobalExceptionHandler` to handle all new inventory exceptions.

**File to modify:**
- `src/main/java/com/hexaware/exception/GlobalExceptionHandler.java`

**Requirements:**
- Add handlers for: `InventoryNotFoundException` (404), `ReservationNotFoundException` (404), `InsufficientStockException` (409), `ReservationAlreadyReleasedException` (409), `DuplicateReservationException` (409).
- Add handler for `MethodArgumentNotValidException` (400) returning the validation errors array format from the API design standards.
- Add handler for `DataIntegrityViolationException` (409) for duplicate reservation DB constraint violations.
- All error responses include `status`, `error`, `message`, and `timestamp` fields.
- Use a consistent `ErrorResponse` record/class for the response body.

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 12: Update SecurityConfig

Update `SecurityConfig` to secure the new inventory endpoints.

**File to modify:**
- `src/main/java/com/hexaware/config/SecurityConfig.java`

**Requirements:**
- `GET /api/v1/inventories/**` → `hasAnyRole("ADMIN", "SERVICE")`
- `POST /api/v1/inventories/bulk-update` → `hasRole("SERVICE")`
- `POST /api/v1/stock-reservations` → `hasRole("SERVICE")`
- `DELETE /api/v1/stock-reservations/**` → `hasRole("SERVICE")`
- `/swagger-ui/**` and `/v3/api-docs/**` → `permitAll()`
- Existing `/api/v1/users/register` → `permitAll()` (keep)

**Acceptance criteria:**
- `mvn compile` succeeds.

---

## Task 13: Write Unit Tests — InventoryService

Write unit tests for `InventoryService` using Mockito.

**File to create:**
- `src/test/java/com/hexaware/inventory/service/InventoryServiceTest.java`

**Test cases (follow AAA pattern and naming convention):**
- `getByProductId_whenProductExists_returnsInventoryResponse()`
- `getByProductId_whenProductNotFound_throwsInventoryNotFoundException()`
- `bulkUpdate_withNewProducts_createsInventoryRecordsAndReturnsResponses()`
- `bulkUpdate_withExistingProducts_addsQuantityAndReturnsUpdatedResponses()`
- `bulkUpdate_publishesSqsEventForEachUpdatedItem()`

**Acceptance criteria:**
- All tests pass with `mvn test`.

---

## Task 14: Write Unit Tests — ReservationService

Write unit tests for `ReservationService` using Mockito.

**File to create:**
- `src/test/java/com/hexaware/inventory/service/ReservationServiceTest.java`

**Test cases:**
- `reserve_withSufficientStock_createsReservationAndReturnsResponse()`
- `reserve_withInsufficientStock_throwsInsufficientStockException()`
- `reserve_whenProductNotFound_throwsInventoryNotFoundException()`
- `reserve_publishesReservationCreatedSqsEvent()`
- `release_withActiveReservation_releasesAndReturnsResponse()`
- `release_withAlreadyReleasedReservation_throwsReservationAlreadyReleasedException()`
- `release_whenReservationNotFound_throwsReservationNotFoundException()`
- `release_publishesReservationReleasedSqsEvent()`

**Acceptance criteria:**
- All tests pass with `mvn test`.

---

## Task 15: Write Controller Tests

Write MockMvc controller tests for all three controllers.

**Files to create:**
- `src/test/java/com/hexaware/inventory/controller/InventoryControllerTest.java`
- `src/test/java/com/hexaware/inventory/controller/ReservationControllerTest.java`
- `src/test/java/com/hexaware/inventory/controller/StockUpdateControllerTest.java`

**Test cases — InventoryControllerTest:**
- `getByProductId_whenProductExists_returns200WithInventoryResponse()`
- `getByProductId_whenProductNotFound_returns404()`
- `getAll_returns200WithPagedResults()`

**Test cases — ReservationControllerTest:**
- `createReservation_withValidRequest_returns201WithLocationHeader()`
- `createReservation_withInsufficientStock_returns409()`
- `createReservation_withMissingProductId_returns400WithFieldError()`
- `releaseReservation_withActiveReservation_returns200()`
- `releaseReservation_whenNotFound_returns404()`
- `releaseReservation_whenAlreadyReleased_returns409()`

**Test cases — StockUpdateControllerTest:**
- `bulkUpdate_withValidRequest_returns200WithUpdatedLevels()`
- `bulkUpdate_withEmptyItemsList_returns400()`
- `bulkUpdate_withZeroQuantity_returns400WithFieldError()`

**Acceptance criteria:**
- All tests pass with `mvn test`.

---

## Task 16: Write Integration Tests

Write full-stack integration tests using Testcontainers (PostgreSQL) and LocalStack (SQS).

**File to create:**
- `src/test/java/com/hexaware/inventory/integration/InventoryIntegrationTest.java`

**Test cases:**
- `reserve_withSufficientStock_persistsReservationAndUpdatesInventory()`
- `reserve_withInsufficientStock_returns409AndDoesNotChangeDatabase()`
- `reserve_concurrentRequests_onlyOneSucceedsWhenStockIsOne()`
- `release_afterReservation_restoresAvailableQuantity()`
- `bulkUpdate_addsStockAndPublishesEventToLocalStackSqs()`
- `getByProductId_afterBulkUpdate_returnsCorrectLevels()`

**Setup:**
- `@SpringBootTest(webEnvironment = RANDOM_PORT)`
- `@Testcontainers` with static `PostgreSQLContainer` and `LocalStackContainer`
- `@DynamicPropertySource` to wire both containers into Spring context
- `@BeforeEach` to clean database state between tests

**Acceptance criteria:**
- All tests pass with `mvn test` (requires Docker).

---

## Task 17: Update application.properties

Add all new configuration properties needed by the inventory service.

**File to modify:**
- `src/main/resources/application.properties`

**Properties to add:**
```properties
# AWS SQS
aws.sqs.region=us-east-1
aws.sqs.inventory-events-queue-url=https://sqs.us-east-1.amazonaws.com/000000000000/inventory-events
aws.sqs.endpoint-override=

# OpenAPI / Swagger
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

**Acceptance criteria:**
- Application starts without missing-property errors.
