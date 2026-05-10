# Design: Inventory Management Service

## Package Structure

Following the project's layered architecture under `com.hexaware`:

```
com.hexaware.inventory/
  controller/
    InventoryController.java        ← GET stock levels (admin)
    ReservationController.java      ← POST/DELETE reservations (order service)
    StockUpdateController.java      ← POST bulk updates (WMS)
  service/
    InventoryService.java           ← Stock query & bulk update logic
    ReservationService.java         ← Reserve / release logic
    SqsPublisherService.java        ← SQS event publishing
  repository/
    InventoryRepository.java        ← JPA repo for InventoryItem
    StockReservationRepository.java ← JPA repo for StockReservation
  entity/
    InventoryItem.java              ← JPA entity (product stock record)
    StockReservation.java           ← JPA entity (per-order reservation)
  dto/
    request/
      BulkStockUpdateRequest.java   ← List<StockUpdateEntry>
      StockUpdateEntry.java         ← { productId, quantityToAdd }
      CreateReservationRequest.java ← { productId, orderId, quantity }
    response/
      InventoryResponse.java        ← Stock levels for one product
      ReservationResponse.java      ← Reservation details
      BulkStockUpdateResponse.java  ← List<InventoryResponse>
  event/
    InventoryChangedEvent.java      ← SQS message payload (record)
    EventType.java                  ← Enum: RESERVATION_CREATED, RESERVATION_RELEASED, STOCK_UPDATED
  exception/
    InsufficientStockException.java      ← 409 when available < requested
    ReservationNotFoundException.java    ← 404 when reservation missing
    ReservationAlreadyReleasedException.java ← 409 when already released
    DuplicateReservationException.java   ← 409 for duplicate orderId+productId
    InventoryNotFoundException.java      ← 404 when no inventory record
  config/
    SqsConfig.java                  ← AWS SQS client bean
```

---

## Data Model

### `inventory_items` table

| Column              | Type          | Constraints                        |
|---------------------|---------------|------------------------------------|
| `id`                | BIGSERIAL     | PK                                 |
| `product_id`        | VARCHAR(255)  | NOT NULL, UNIQUE                   |
| `quantity_on_hand`  | INTEGER       | NOT NULL, DEFAULT 0, CHECK >= 0    |
| `quantity_reserved` | INTEGER       | NOT NULL, DEFAULT 0, CHECK >= 0    |
| `last_updated_at`   | TIMESTAMPTZ   | NOT NULL                           |
| `version`           | BIGINT        | NOT NULL (optimistic lock)         |

`quantityAvailable` is a derived value: `quantityOnHand - quantityReserved`. It is computed in the entity getter, never stored.

### `stock_reservations` table

| Column        | Type         | Constraints                              |
|---------------|--------------|------------------------------------------|
| `id`          | BIGSERIAL    | PK                                       |
| `product_id`  | VARCHAR(255) | NOT NULL, FK → inventory_items.product_id (logical) |
| `order_id`    | VARCHAR(255) | NOT NULL                                 |
| `quantity`    | INTEGER      | NOT NULL, CHECK > 0                      |
| `status`      | VARCHAR(20)  | NOT NULL, DEFAULT 'ACTIVE'               |
| `created_at`  | TIMESTAMPTZ  | NOT NULL                                 |

Unique constraint on `(product_id, order_id)` to prevent duplicate reservations.

---

## Entity Design

### `InventoryItem.java`

```java
@Entity
@Table(name = "inventory_items")
@Getter @Setter @NoArgsConstructor @Builder
@Slf4j
public class InventoryItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String productId;

    @Column(nullable = false)
    private int quantityOnHand;

    @Column(nullable = false)
    private int quantityReserved;

    @Column(nullable = false)
    private Instant lastUpdatedAt;

    @Version
    private Long version;

    public int getQuantityAvailable() {
        return quantityOnHand - quantityReserved;
    }
}
```

### `StockReservation.java`

```java
@Entity
@Table(name = "stock_reservations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "order_id"}))
@Getter @Setter @NoArgsConstructor @Builder
public class StockReservation {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String productId;

    @Column(nullable = false)
    private String orderId;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;   // ACTIVE | RELEASED

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
```

---

## API Design

All endpoints are under `/api/v1/`. Follows team API design standards.

### Inventory (Admin reads)

| Method | Path                          | Description                        | Auth         |
|--------|-------------------------------|------------------------------------|--------------|
| GET    | `/api/v1/inventories/{productId}` | Get stock levels for one product | ADMIN/SERVICE |
| GET    | `/api/v1/inventories`         | Paginated list of all stock levels | ADMIN        |

### Reservations (Order Service)

| Method | Path                                    | Description              | Auth    |
|--------|-----------------------------------------|--------------------------|---------|
| POST   | `/api/v1/stock-reservations`            | Create a reservation     | SERVICE |
| DELETE | `/api/v1/stock-reservations/{reservationId}` | Release a reservation | SERVICE |

### Stock Updates (WMS)

| Method | Path                          | Description              | Auth    |
|--------|-------------------------------|--------------------------|---------|
| POST   | `/api/v1/inventories/bulk-update` | Bulk restock update  | SERVICE |

---

## Service Logic

### `ReservationService.reserve(CreateReservationRequest)`

1. Load `InventoryItem` by `productId` — throw `InventoryNotFoundException` if absent.
2. Check `quantityAvailable >= quantity` — throw `InsufficientStockException` if not.
3. Increment `quantityReserved` by `quantity`, set `lastUpdatedAt = Instant.now()`.
4. Save `InventoryItem`.
5. Persist new `StockReservation` with status `ACTIVE`.
6. Publish `InventoryChangedEvent` (type `RESERVATION_CREATED`) via `SqsPublisherService`.
7. Return `ReservationResponse`.

Duplicate `(productId, orderId)` is caught by the DB unique constraint and translated to `DuplicateReservationException` by the exception handler.

### `ReservationService.release(Long reservationId)`

1. Load `StockReservation` — throw `ReservationNotFoundException` if absent.
2. Check `status == ACTIVE` — throw `ReservationAlreadyReleasedException` if not.
3. Load `InventoryItem` by `productId`.
4. Decrement `quantityReserved` by `quantity`, set `lastUpdatedAt = Instant.now()`.
5. Save `InventoryItem`.
6. Set reservation `status = RELEASED`, save.
7. Publish `InventoryChangedEvent` (type `RESERVATION_RELEASED`).
8. Return `ReservationResponse`.

### `InventoryService.bulkUpdate(BulkStockUpdateRequest)`

1. Validate all entries have `quantityToAdd >= 1` (Bean Validation handles this).
2. For each entry: load or create `InventoryItem` for `productId`.
3. Add `quantityToAdd` to `quantityOnHand`, set `lastUpdatedAt`.
4. Save all items.
5. Publish one `InventoryChangedEvent` (type `STOCK_UPDATED`) per updated item.
6. Return `BulkStockUpdateResponse` with updated levels for all items.

Entire method is `@Transactional` — all-or-nothing.

---

## SQS Integration

### `SqsConfig.java`

Creates an `SqsAsyncClient` bean using the AWS SDK v2. Queue URL is injected from `application.properties` (`aws.sqs.inventory-events-queue-url`).

### `SqsPublisherService.java`

- Accepts an `InventoryChangedEvent` record.
- Serialises to JSON using Jackson `ObjectMapper`.
- Calls `sqsAsyncClient.sendMessage(...)`.
- On failure: logs the error at `ERROR` level, does **not** rethrow (best-effort).

### `InventoryChangedEvent` (Java record)

```java
public record InventoryChangedEvent(
    String eventId,           // UUID
    String productId,
    int quantityOnHand,
    int quantityReserved,
    int quantityAvailable,
    EventType eventType,
    Instant occurredAt
) {}
```

---

## Exception Handling

`GlobalExceptionHandler` (extends existing one or replaces it) maps exceptions to HTTP responses per the API design standards:

| Exception                          | HTTP Status | Error body format          |
|------------------------------------|-------------|----------------------------|
| `InventoryNotFoundException`       | 404         | standard error body        |
| `ReservationNotFoundException`     | 404         | standard error body        |
| `InsufficientStockException`       | 409         | standard error body        |
| `ReservationAlreadyReleasedException` | 409      | standard error body        |
| `DuplicateReservationException`    | 409         | standard error body        |
| `MethodArgumentNotValidException`  | 400         | validation errors body     |
| `DataIntegrityViolationException`  | 409         | duplicate reservation body |

---

## Security

Extend `SecurityConfig` to permit:
- `GET /api/v1/inventories/**` → `ROLE_ADMIN` or `ROLE_SERVICE`
- `POST /api/v1/stock-reservations` → `ROLE_SERVICE`
- `DELETE /api/v1/stock-reservations/**` → `ROLE_SERVICE`
- `POST /api/v1/inventories/bulk-update` → `ROLE_SERVICE`
- `/swagger-ui/**`, `/v3/api-docs/**` → permit all (dev convenience)

---

## Dependencies to Add (pom.xml)

| Dependency | Purpose |
|---|---|
| `software.amazon.awssdk:sqs` | AWS SQS SDK v2 |
| `springdoc-openapi-starter-webmvc-ui:2.x` | OpenAPI / Swagger UI |
| `org.mapstruct:mapstruct` | DTO ↔ Entity mapping |
| `org.mapstruct:mapstruct-processor` | MapStruct annotation processor |
| `org.testcontainers:junit-jupiter` | Testcontainers JUnit 5 integration |
| `org.testcontainers:postgresql` | PostgreSQL Testcontainer |
| `org.testcontainers:localstack` | LocalStack for SQS tests |

---

## Test Structure

```
src/test/java/com/hexaware/
  inventory/
    service/
      InventoryServiceTest.java         ← Unit tests (Mockito)
      ReservationServiceTest.java       ← Unit tests (Mockito)
    controller/
      InventoryControllerTest.java      ← MockMvc tests
      ReservationControllerTest.java    ← MockMvc tests
      StockUpdateControllerTest.java    ← MockMvc tests
    integration/
      InventoryIntegrationTest.java     ← Full-stack (Testcontainers + LocalStack)
```
