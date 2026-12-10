# Architecture and REST API Design

## 1. Layered Architecture Overview

The system follows a layered architecture to separate HTTP handling, business logic, and data persistence. Each layer only talks to the layer directly below it, and business services depend on interfaces rather than concrete storage or notification implementations.

![Layered Architecture](diagrams/architecture_diagram.png)

### Layer Responsibilities

1. **Client / UI Layer**
   - Sends HTTP requests (`GET`, `POST`, `PUT`, `DELETE`) with JSON payloads to the REST API and displays success or error responses.
2. **Controller Layer (`controller`)**
   - `EquipmentController`, `ReservationController`, `CheckoutController`
   - Receives HTTP requests, maps parameters and request bodies, delegates operations to the service layer, and returns appropriate `ResponseEntity` status codes (`200`, `201`, `204`, `400`, `403`, `404`, `409`).
   - Contains no business rules or direct repository access.
3. **Service Layer (`service`)**
   - `EquipmentService`, `ReservationService`, `CheckoutService`
   - Enforces all domain and business rules: staff role authorization, equipment availability checks, role-based active reservation/checkout limits (via `RoleLimitConfig`), reservation-to-checkout conversion, due-date calculation, equipment status updates, and triggering notifications.
4. **Repository & Notification Interfaces (`repository`, `service`)**
   - `IUserRepository`, `IEquipmentRepository`, `IReservationRepository`, `ICheckoutRepository`, `INotificationService`
   - Define the contracts the service layer depends on so business logic is completely decoupled from concrete persistence or notification technology.
5. **Repository & Notification Implementations (`repository`, `service`)**
   - `DatabaseUserRepository`, `DatabaseEquipmentRepository`, `DatabaseReservationRepository`, `DatabaseCheckoutRepository`, `ConsoleNotificationService`
   - Implement the interfaces above. For local grading and testing with zero external setup, the `Database*Repository` classes use thread-safe in-memory storage seeded with sample users and equipment, and can be swapped for JPA/SQL implementations without modifying any service class.
6. **Domain & Configuration Layer (`model`, `config`)**
   - Domain classes: `User` (with subclasses `Student`, `Faculty`, `Staff`), `Equipment`, `Reservation`, `Checkout`.
   - Enums: `Role`, `EquipmentStatus`, `ReservationStatus`, `CheckoutStatus`.
   - Config: `RoleLimitConfig` holds configurable active limits per role (`studentLimit`, `facultyLimit`) loaded from `application.properties`.

### Planned Package Structure

```text
src/main/java/com/campus/equipment/
├── CampusEquipmentApplication.java
├── config/
│   └── RoleLimitConfig.java
├── exception/
│   └── InvalidOperationException.java, ResourceNotFoundException.java, UnauthorizedActionException.java
├── model/
│   ├── User.java, Student.java, Faculty.java, Staff.java
│   ├── Equipment.java, Reservation.java, Checkout.java
│   └── Role.java, EquipmentStatus.java, ReservationStatus.java, CheckoutStatus.java
├── repository/
│   ├── IUserRepository.java, DatabaseUserRepository.java
│   ├── IEquipmentRepository.java, DatabaseEquipmentRepository.java
│   ├── IReservationRepository.java, DatabaseReservationRepository.java
│   └── ICheckoutRepository.java, DatabaseCheckoutRepository.java
├── service/
│   ├── EquipmentService.java, ReservationService.java, CheckoutService.java
│   └── INotificationService.java, ConsoleNotificationService.java
└── controller/
    ├── EquipmentController.java, ReservationController.java, CheckoutController.java
    └── GlobalExceptionHandler.java
```

### Dependency Injection and SOLID Principles

- **Constructor-Based Dependency Injection:** Every controller and service receives its dependencies through its constructor (e.g., `EquipmentService(IEquipmentRepository equipmentRepository, IUserRepository userRepository)`). No service instantiates a concrete repository with `new`. This lets Spring wire the application at runtime and lets JUnit + Mockito inject mocks directly during unit tests without a live database.
- **Single Responsibility (SRP):** Controllers only handle HTTP translation, services enforce business rules, `RoleLimitConfig` manages configurable role limits, and repositories handle persistence.
- **Open/Closed (OCP):** Adding a new notification channel (such as `EmailNotificationService`) or switching persistence to PostgreSQL/JPA only requires adding new implementations of `INotificationService` or `I*Repository` without changing existing service code.
- **Liskov Substitution (LSP):** `Student`, `Faculty`, and `Staff` extend `User` and work cleanly anywhere a `User` is expected.
- **Interface Segregation (ISP):** Data access is split into focused interfaces (`IUserRepository`, `IEquipmentRepository`, `IReservationRepository`, `ICheckoutRepository`) so each service only depends on the operations it needs.
- **Dependency Inversion (DIP):** High-level services depend on `I*` interfaces rather than concrete `Database*Repository` or `ConsoleNotificationService` classes.

---

## 2. REST API Design

All endpoints use consistent plural resource paths under `/api` and exchange JSON payloads. Because the system does not include a separate login/JWT service, requests that require role or ownership checks pass `userId` or `staffId` explicitly as a request parameter or JSON field.

### Endpoint Summary

| Resource | Method | Endpoint | Controller Method | Success Status | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Equipment | `GET` | `/api/equipment` | `searchEquipment(type)` | `200 OK` | List all equipment, or filter by optional `?type=...` query parameter |
| Equipment | `GET` | `/api/equipment/{id}` | `getEquipmentById(id)` | `200 OK` | Get details for a single equipment item |
| Equipment | `GET` | `/api/equipment/{id}/availability` | `isAvailable(id)` | `200 OK` | Check whether an equipment item is currently `AVAILABLE` (`true`/`false`) |
| Equipment | `POST` | `/api/equipment` | `addEquipment(staffId, equip)` | `201 Created` | Add a new equipment record (`STAFF` role required) |
| Equipment | `PUT` | `/api/equipment/{id}` | `updateEquipment(staffId, id, equip)` | `200 OK` | Update equipment details or status (`STAFF` role required) |
| Reservations | `POST` | `/api/reservations` | `reserveEquipment(userId, equipmentId)` | `201 Created` | Create a reservation for an available equipment item |
| Reservations | `GET` | `/api/reservations/{id}` | `getReservationById(id)` | `200 OK` | View a reservation by ID |
| Reservations | `GET` | `/api/reservations?userId={userId}` | `getUserReservations(userId)` | `200 OK` | List a user's active reservations |
| Reservations | `DELETE` | `/api/reservations/{id}?userId={userId}` | `cancelReservation(userId, id)` | `204 No Content` | Cancel an eligible active reservation owned by the user |
| Checkouts | `POST` | `/api/checkouts` | `checkoutEquipment(staffId, userId, equipmentId)` | `201 Created` | Check out available or reserved equipment to a user (`STAFF` required) |
| Checkouts | `PUT` | `/api/checkouts/{id}/return?staffId={staffId}` | `returnEquipment(staffId, id)` | `200 OK` | Process an equipment return (`STAFF` required) |
| Checkouts | `GET` | `/api/checkouts?userId={userId}` | `getUserCheckouts(userId)` | `200 OK` | List a user's active checkouts |

### Key API Design Decisions

- **Consistent resource naming:** Resources are grouped cleanly into `/api/equipment`, `/api/reservations`, and `/api/checkouts`.
- **Filtering via query parameters:** `GET /api/equipment?type=CAMERA` returns filtered equipment while `GET /api/equipment` returns all equipment. Similarly, `GET /api/reservations?userId=1` and `GET /api/checkouts?userId=1` return a user's active activity (FR-2).
- **Explicit return action:** `PUT /api/checkouts/{id}/return` models the return state transition clearly (`ACTIVE` → `RETURNED` and equipment status → `AVAILABLE`).
- **Standard HTTP error codes:**
  - `400 Bad Request`: missing or invalid input (e.g., blank equipment name).
  - `403 Forbidden`: unauthorized role or attempting to cancel another user's reservation.
  - `404 Not Found`: unknown user, equipment, reservation, or checkout ID.
  - `409 Conflict`: business-rule violation (item unavailable, item in `MAINTENANCE`, reservation/checkout limit reached, or item already returned).

---

### Representative Request and Response Examples

#### 1. Search Equipment by Type
`GET /api/equipment?type=CAMERA`

Response (`200 OK`):
```json
[
  {
    "id": 101,
    "name": "Canon EOS R50",
    "type": "CAMERA",
    "status": "AVAILABLE"
  }
]
```

#### 2. Add Equipment (Staff Only)
`POST /api/equipment?staffId=3`

Request Body:
```json
{
  "name": "Sony Alpha A7",
  "type": "CAMERA"
}
```

Response (`201 Created`):
```json
{
  "id": 105,
  "name": "Sony Alpha A7",
  "type": "CAMERA",
  "status": "AVAILABLE"
}
```

#### 3. Create Reservation
`POST /api/reservations`

Request Body:
```json
{
  "userId": 1,
  "equipmentId": 101
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "user": {
    "id": 1,
    "name": "Alex Student",
    "email": "alex@oakland.edu",
    "role": "STUDENT"
  },
  "equipment": {
    "id": 101,
    "name": "Canon EOS R50",
    "type": "CAMERA",
    "status": "RESERVED"
  },
  "reservationDate": "2026-12-06",
  "status": "ACTIVE"
}
```

#### 4. Check Out Equipment (Staff Only)
`POST /api/checkouts`

Request Body:
```json
{
  "staffId": 3,
  "userId": 1,
  "equipmentId": 101
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "user": {
    "id": 1,
    "name": "Alex Student",
    "email": "alex@oakland.edu",
    "role": "STUDENT"
  },
  "equipment": {
    "id": 101,
    "name": "Canon EOS R50",
    "type": "CAMERA",
    "status": "CHECKED_OUT"
  },
  "checkoutDate": "2026-12-06",
  "dueDate": "2026-12-13",
  "status": "ACTIVE"
}
```

#### 5. Return Equipment (Staff Only)
`PUT /api/checkouts/1/return?staffId=3`

Response (`200 OK`):
```json
{
  "id": 1,
  "user": {
    "id": 1,
    "name": "Alex Student",
    "email": "alex@oakland.edu",
    "role": "STUDENT"
  },
  "equipment": {
    "id": 101,
    "name": "Canon EOS R50",
    "type": "CAMERA",
    "status": "AVAILABLE"
  },
  "checkoutDate": "2026-12-06",
  "dueDate": "2026-12-13",
  "status": "RETURNED"
}
```

#### 6. Error Response Example (Business Rule Violation)
`POST /api/reservations` (when equipment is in `MAINTENANCE` or user has reached their role limit)

Response (`409 Conflict`):
```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Equipment 102 is currently unavailable for reservation (status: MAINTENANCE)."
}
```
