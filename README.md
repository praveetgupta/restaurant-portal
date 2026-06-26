# Restaurant Partner Portal

A production-style web application that lets a restaurant owner manage their menu, process incoming orders, and track daily revenue — built as a take-home assignment.

---

## Overview

The portal provides two interfaces over the same backend:

| Interface | Path | Purpose |
|-----------|------|---------|
| Server-rendered UI | `/` | Thymeleaf pages for dashboard, profile, menu, and order management |
| REST API | `/api/…` | JSON endpoints consumed by the UI and testable via Postman |

On first run, a Flyway seed migration populates a demo restaurant (Spice Garden) with 3 categories, 6 menu items, and 3 orders in different states — so the dashboard shows live revenue the moment you open it.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.3.5 |
| Persistence | Spring Data JPA / Hibernate 6 |
| Database | PostgreSQL 16 (production), H2 in PostgreSQL mode (tests) |
| Migrations | Flyway |
| UI templating | Thymeleaf 3 |
| Validation | Jakarta Bean Validation |
| Boilerplate | Lombok |
| Build | Maven 3.9 |
| Container | Docker / Docker Compose |

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│  Browser / Postman                                  │
└──────────────┬──────────────┬───────────────────────┘
               │ HTML forms   │ JSON
       ┌───────▼──────┐ ┌─────▼────────┐
       │  MVC         │ │  REST        │   controller/
       │  Controllers │ │  Controllers │
       └───────┬──────┘ └─────┬────────┘
               └──────┬───────┘
                      │ DTOs (Java records)
               ┌──────▼──────────────────┐
               │      Service layer      │   service/
               │  - RestaurantService    │
               │  - MenuService          │
               │  - OrderService         │
               │  - DashboardService     │
               └──────┬──────────────────┘
                      │
               ┌──────▼──────────────────┐
               │  Repository layer       │   repository/
               │  Spring Data JPA        │
               └──────┬──────────────────┘
                      │
               ┌──────▼──────────────────┐
               │  Domain / Entities      │   domain/
               │  + OrderStatusTransition│
               └──────┬──────────────────┘
                      │
               ┌──────▼──────────────────┐
               │  PostgreSQL 16          │
               └─────────────────────────┘
```

### Key design decisions

**DTOs as API boundary** — Entities never leave the service layer. All controllers receive and return Java record DTOs (`*Request` / `*Response`). Mapping is done via static factory methods on the response records.

**Server-side total computation** — `OrderService.createOrder` calculates `total` by summing `price × quantity` for each line item from the live menu. The client-sent total (if any) is ignored.

**Price snapshotting** — At order time, `menuItemName` and `unitPrice` are copied into `OrderItem`. Later price or name changes on the menu do not alter historical orders.

**Order status state machine** — `OrderStatusTransition` holds a `Map<OrderStatus, Set<OrderStatus>>` of legal edges. Calling `assertTransition(from, to)` throws `InvalidStatusTransitionException` (→ HTTP 409) for any illegal jump. The UI renders only the buttons for currently-reachable states.

**Flyway owns the schema** — `ddl-auto=validate`. Hibernate checks that entities match the DB; Flyway creates and evolves it. Tests use H2 with `ddl-auto=create-drop` and Flyway disabled.

---

## Setup & Run

### Prerequisites

- Java 21
- Maven 3.9+
- Docker Desktop (for PostgreSQL)

### Steps

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. Run the application (Flyway runs V1 + V2 automatically on first start)
mvn spring-boot:run

# 3. Open the UI
open http://localhost:8080
```

The app starts on **port 8080**. The Postman collection is at `postman/restaurant-portal.postman_collection.json` — import it and use the pre-set `{{baseUrl}}` variable (`http://localhost:8080`).

### Environment variables (optional overrides)

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/restaurant_portal` | JDBC URL |
| `DB_USER` | `portal` | Database user |
| `DB_PASSWORD` | `portal` | Database password |

### Running tests

```bash
mvn test
```

Tests run against an in-memory H2 database — no Docker required.

---

## API Documentation

Base URL: `http://localhost:8080`

All error responses share a common shape:

```json
{
  "timestamp": "2026-06-26T05:18:11.830Z",
  "status": 409,
  "error": "Conflict",
  "message": "Cannot move order from PLACED to DELIVERED"
}
```

### Restaurants

| Method | Path | Status | Description |
|--------|------|--------|-------------|
| `POST` | `/api/restaurants` | 201 | Create a restaurant |
| `GET` | `/api/restaurants/{id}` | 200 | Get restaurant by ID |
| `PUT` | `/api/restaurants/{id}` | 200 | Update restaurant profile |
| `PATCH` | `/api/restaurants/{id}/online` | 200 | Toggle online / offline |

**POST /api/restaurants**
```json
// Request
{ "name": "Spice Garden", "address": "42 MG Road", "cuisine": "Indian", "contactPhone": "+91-80-4567-8901" }

// Response 201
{ "id": 1, "name": "Spice Garden", "address": "42 MG Road", "cuisine": "Indian",
  "contactPhone": "+91-80-4567-8901", "online": false,
  "createdAt": "2026-06-26T05:00:00Z", "updatedAt": "2026-06-26T05:00:00Z" }
```

---

### Menu — Categories

| Method | Path | Status | Description |
|--------|------|--------|-------------|
| `POST` | `/api/restaurants/{restaurantId}/categories` | 201 | Add a category |
| `GET` | `/api/restaurants/{restaurantId}/categories` | 200 | List categories (sorted by displayOrder) |
| `PUT` | `/api/categories/{id}` | 200 | Update name / order |
| `DELETE` | `/api/categories/{id}` | 204 | Delete category |

**POST /api/restaurants/1/categories**
```json
// Request body — restaurantId comes from the URL, not the body
{ "name": "Starters", "displayOrder": 1 }

// Response 201
{ "id": 1, "restaurantId": 1, "name": "Starters", "displayOrder": 1 }
```

---

### Menu — Items

| Method | Path | Status | Description |
|--------|------|--------|-------------|
| `POST` | `/api/categories/{categoryId}/items` | 201 | Add a menu item |
| `GET` | `/api/restaurants/{restaurantId}/menu` | 200 | All items for the restaurant |
| `PUT` | `/api/items/{id}` | 200 | Update item details |
| `PATCH` | `/api/items/{id}/availability` | 200 | Toggle available flag |
| `DELETE` | `/api/items/{id}` | 204 | Delete item |

**POST /api/categories/1/items**
```json
// Request — categoryId comes from the URL
{ "name": "Paneer Tikka", "description": "Grilled cottage cheese", "price": 180.00, "vegetarian": true }

// Response 201
{ "id": 1, "categoryId": 1, "name": "Paneer Tikka", "description": "Grilled cottage cheese",
  "price": 180.00, "vegetarian": true, "available": true }
```

---

### Orders

| Method | Path | Status | Description |
|--------|------|--------|-------------|
| `POST` | `/api/restaurants/{restaurantId}/orders` | 201 | Place an order (total computed server-side) |
| `GET` | `/api/restaurants/{restaurantId}/orders` | 200 | List orders, newest first |
| `GET` | `/api/orders/{id}` | 200 | Get a single order with line items |
| `PATCH` | `/api/orders/{id}/status` | 200 | Advance status through state machine |

**POST /api/restaurants/1/orders**
```json
// Request
{ "customerName": "Ravi Patel", "items": [{ "menuItemId": 1, "quantity": 2 }, { "menuItemId": 4, "quantity": 1 }] }

// Response 201 — total is server-computed (2×180 + 1×260 = 620)
{ "id": 4, "restaurantId": 1, "customerName": "Ravi Patel", "status": "PLACED",
  "total": 620.00, "createdAt": "2026-06-26T05:30:00Z",
  "items": [
    { "id": 7, "menuItemName": "Paneer Tikka", "unitPrice": 180.00, "quantity": 2 },
    { "id": 8, "menuItemName": "Dal Makhani",  "unitPrice": 260.00, "quantity": 1 }
  ]
}
```

**PATCH /api/orders/1/status**
```json
// Request
{ "newStatus": "ACCEPTED" }

// Response 200
{ "id": 1, "status": "ACCEPTED", ... }

// Illegal jump — PLACED → DELIVERED → 409 Conflict
{ "timestamp": "...", "status": 409, "error": "Conflict",
  "message": "Cannot move order from PLACED to DELIVERED" }
```

---

### Dashboard

| Method | Path | Status | Description |
|--------|------|--------|-------------|
| `GET` | `/api/restaurants/{restaurantId}/dashboard` | 200 | Today's stats |

```json
// Response
{ "todayOrderCount": 3, "todayRevenue": 660.00, "online": true }
```

---

### Health

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/actuator/health` | Spring Boot Actuator liveness check |

---

## Order Status Lifecycle

```
                    ┌─────────┐
           ┌───────▶│ REJECTED│ (terminal)
           │        └─────────┘
           │
      ┌────┴────┐        ┌──────────┐
      │ PLACED  │───────▶│ ACCEPTED │
      └─────────┘        └────┬─────┘
                              │  └───────────────▶ REJECTED (terminal)
                              ▼
                        ┌──────────┐
                        │PREPARING │
                        └────┬─────┘
                             ▼
                         ┌───────┐
                         │ READY │
                         └───┬───┘
                             ▼
                    ┌─────────────────┐
                    │ OUT_FOR_DELIVERY│
                    └────────┬────────┘
                             ▼
                       ┌───────────┐
                       │ DELIVERED │ (terminal)
                       └───────────┘
```

Implemented in `OrderStatusTransition.java` as an immutable `Map<OrderStatus, Set<OrderStatus>>`. Any attempt to move to a non-adjacent state returns **HTTP 409 Conflict**.

---

## AI Tools Used

- **Claude Code** (Anthropic) — used as the primary coding agent throughout the project: scaffolding the project structure, generating entities, repositories, services, controllers, Thymeleaf templates, CSS, Flyway migrations, and tests. All generated code was reviewed and verified to compile and run correctly.
- **Claude** (Anthropic) — used for architectural planning: deciding the layered structure, state machine design, DTO boundary conventions, and the snapshotting approach for order items.

---

## Assumptions

1. **Single-tenant** — the portal manages exactly one restaurant. The MVC controllers are hardcoded to `restaurantId = 1`. A multi-tenant extension would add an auth layer and derive the restaurant ID from the session.

2. **No authentication** — the REST API and UI have no login or RBAC. This was intentionally left out of scope for the take-home.

3. **UTC timestamps** — all `Instant` values are stored and displayed in UTC. "Today's revenue" means midnight UTC to the current moment. A production system would use the restaurant's configured timezone.

4. **Orders are immutable once placed** — items (name, price) are snapshotted into `order_item` at creation time. There is no edit-order flow.

5. **Total is always server-computed** — the `total` field on `Order` is calculated from `Σ(unitPrice × quantity)` at the moment the order is created. No client-supplied total is trusted.

6. **Menu items can be deleted even if they appear in existing orders** — historical orders retain the snapshot. Deleting a menu item does not cascade to `order_item`.

7. **Categories are restaurant-scoped** — a category cannot be moved to a different restaurant after creation.

8. **No pagination** — order lists and menu item lists are returned in full. Pagination would be needed for production at scale.
