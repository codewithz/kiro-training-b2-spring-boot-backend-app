# Requirements: Inventory Management Service

## Overview

An Inventory Management Service for the e-commerce platform that tracks product stock levels, handles reservations for pending orders, and publishes change events to Amazon SQS. It is consumed by the Order Service, Warehouse Management System, and Admin Dashboard.

---

## Functional Requirements

### FR-1: Stock Level Tracking

**FR-1.1** The system shall maintain three stock quantities per product:
- `quantityOnHand` — total physical units in the warehouse
- `quantityReserved` — units held for pending (unconfirmed) orders
- `quantityAvailable` — derived as `quantityOnHand - quantityReserved`

**FR-1.2** `quantityAvailable` shall never be negative. Any operation that would make it negative must be rejected.

**FR-1.3** `quantityOnHand` and `quantityReserved` shall never be negative.

**FR-1.4** Each inventory record shall be associated with exactly one product, identified by a `productId` (UUID string supplied by the caller — this service does not own the product catalogue).

**FR-1.5** Each inventory record shall record the timestamp of its last modification (`lastUpdatedAt`).

---

### FR-2: Stock Reservation (Order Placement)

**FR-2.1** The Order Service shall be able to create a reservation by supplying a `productId`, an `orderId`, and a `quantity`.

**FR-2.2** On a successful reservation:
- `quantityReserved` increases by `quantity`
- `quantityAvailable` decreases by `quantity` (derived)
- `quantityOnHand` is unchanged

**FR-2.3** If `quantityAvailable < quantity`, the reservation shall be rejected with a `409 Conflict` response and no state shall be changed.

**FR-2.4** Each reservation shall be stored as a separate `StockReservation` record containing `reservationId`, `productId`, `orderId`, `quantity`, `status` (`ACTIVE` | `RELEASED`), and `createdAt`.

**FR-2.5** Duplicate reservations for the same `orderId` and `productId` shall be rejected with `409 Conflict`.

---

### FR-3: Reservation Release (Order Cancellation / Expiry)

**FR-3.1** The Order Service shall be able to release a reservation by supplying its `reservationId`.

**FR-3.2** On a successful release:
- `quantityReserved` decreases by the reservation's `quantity`
- `quantityAvailable` increases by the same amount (derived)
- `quantityOnHand` is unchanged
- The reservation `status` is set to `RELEASED`

**FR-3.3** Attempting to release an already-released reservation shall return `409 Conflict`.

**FR-3.4** Attempting to release a non-existent reservation shall return `404 Not Found`.

---

### FR-4: SQS Event Publishing

**FR-4.1** Whenever `quantityAvailable` changes (reservation created, reservation released, stock updated), the service shall publish an `InventoryChangedEvent` to an Amazon SQS queue.

**FR-4.2** The event payload shall include: `eventId` (UUID), `productId`, `quantityOnHand`, `quantityReserved`, `quantityAvailable`, `eventType` (`RESERVATION_CREATED` | `RESERVATION_RELEASED` | `STOCK_UPDATED`), and `occurredAt` (ISO-8601 timestamp).

**FR-4.3** SQS publishing failures shall be logged as errors but shall not roll back the database transaction (best-effort delivery).

---

### FR-5: Bulk Stock Update (Warehouse Restocking)

**FR-5.1** The Warehouse Management System shall be able to submit a bulk update containing a list of `{ productId, quantityToAdd }` pairs in a single request.

**FR-5.2** Each item in the bulk update shall increase `quantityOnHand` by `quantityToAdd`. `quantityAvailable` increases by the same amount.

**FR-5.3** `quantityToAdd` must be a positive integer (≥ 1). Items with invalid values shall cause the entire request to be rejected with `400 Bad Request`.

**FR-5.4** If a product does not yet have an inventory record, one shall be created with `quantityOnHand = quantityToAdd`, `quantityReserved = 0`.

**FR-5.5** The response shall include the updated stock levels for every product in the request.

**FR-5.6** The bulk update shall be processed atomically — either all items succeed or none are persisted.

---

### FR-6: Admin Stock Level Query

**FR-6.1** Administrators shall be able to retrieve the current stock levels for a single product by `productId`.

**FR-6.2** Administrators shall be able to retrieve a paginated list of all inventory records, sorted by `lastUpdatedAt` descending by default.

**FR-6.3** If no inventory record exists for the requested `productId`, the service shall return `404 Not Found`.

---

## Non-Functional Requirements

**NFR-1** All write operations that modify stock quantities shall be protected by optimistic locking (`@Version`) to prevent lost updates under concurrent access.

**NFR-2** The `POST /reservations` endpoint must handle concurrent requests for the same product safely — only one reservation shall succeed if it would exhaust available stock.

**NFR-3** All endpoints shall be secured. Stock-read endpoints require `ROLE_ADMIN` or `ROLE_SERVICE`. Reservation and release endpoints require `ROLE_SERVICE`. Bulk update requires `ROLE_SERVICE`.

**NFR-4** The service shall expose an OpenAPI (Swagger UI) spec at `/swagger-ui.html`.

**NFR-5** All API responses shall use camelCase JSON field names.

**NFR-6** Timestamps shall be serialised as ISO-8601 strings in UTC.
