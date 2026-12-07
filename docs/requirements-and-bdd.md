# Campus Equipment Reservation & Checkout System — Requirements and BDD

## System Users / Actors

- **Student:** Search equipment, view availability, reserve eligible equipment, cancel eligible reservations, and view personal reservations and checkouts (subject to Student role limits).
- **Faculty:** Same user reservation functions as Student, with configurable role-based limits that may differ from Student limits.
- **Staff / Administrator:** Add and update equipment records (including maintenance status), and process equipment checkouts and returns.

## Functional Requirements

- **FR-1 (User and Role Support):** The system shall distinguish among Student, Faculty, and Staff/Administrator roles.
- **FR-2 (View User Activity):** A user shall be able to view their current reservations and active checkouts.
- **FR-3 (Equipment Information):** The system shall maintain equipment information including an identifier, name, type, status, and availability.
- **FR-4 (Equipment Status):** Equipment shall support at least `AVAILABLE`, `RESERVED`, `CHECKED_OUT`, and `MAINTENANCE` states.
- **FR-5 (Equipment Administration):** Authorized staff shall be able to add and update equipment information.
- **FR-6 (Search Equipment):** A user shall be able to search for equipment and filter results by at least one criterion such as equipment type.
- **FR-7 (View Availability):** The system shall display whether equipment is available for reservation or checkout.
- **FR-8 (Create Reservation):** An eligible user shall be able to reserve available equipment.
- **FR-9 (Prevent Invalid Reservation):** The system shall prevent reservation of equipment that is unavailable or otherwise ineligible for reservation.
- **FR-10 (Reservation Limits):** The system shall enforce a configurable maximum number of active reservations and/or checkouts for a user role (e.g., Student vs. Faculty).
- **FR-11 (Cancel Reservation):** A user shall be able to cancel an eligible reservation.
- **FR-12 (Checkout Equipment):** Authorized staff shall be able to check out eligible equipment to an eligible user.
- **FR-13 (Checkout Data):** The system shall record the checkout date and due date.
- **FR-14 (Return Equipment):** Authorized staff shall be able to process an equipment return.
- **FR-15 (Availability Update):** The system shall update equipment status/availability when reservation, checkout, return, or maintenance operations occur.
- **FR-16 (Notification):** The system shall generate a notification when a reservation or checkout is successfully completed.
- **FR-17 (REST API):** The system shall expose major operations through REST endpoints using appropriate HTTP methods and JSON data.

## Non-Functional Requirements

- **NFR-1 (Maintainability):** Business rules shall be separated from UI/controller and database-access concerns.
- **NFR-2 (Testability):** Service-layer business logic shall be testable without requiring a live database (using JUnit and Mockito with at least 80% JaCoCo coverage).
- **NFR-3 (Modularity):** Components shall have clear responsibilities and use interfaces (`I*Repository`, `INotificationService`) at appropriate boundaries with constructor-based dependency injection.
- **NFR-4 (Usability):** The user interface or REST API shall provide clear success and error feedback (appropriate HTTP status codes and descriptive messages).
- **NFR-5 (Reliability):** Invalid operations shall be rejected without leaving inconsistent reservation, checkout, or equipment state.
- **NFR-6 (Code Quality):** Code shall use meaningful names, appropriate encapsulation, SOLID principles, and consistent formatting.

## Prioritized Product Backlog

| Priority | Story ID | User Story | Primary Actor(s) | Mapped Requirements |
| :--- | :--- | :--- | :--- | :--- |
| High | US-1 | Add Equipment | Staff | FR-1, FR-3, FR-4, FR-5, FR-17 |
| High | US-2 | Search Equipment | Student, Faculty | FR-3, FR-6, FR-17 |
| High | US-3 | View Equipment Availability | Student, Faculty | FR-3, FR-4, FR-7, FR-15, FR-17 |
| High | US-4 | Reserve Equipment | Student, Faculty | FR-1, FR-4, FR-8, FR-9, FR-10, FR-15, FR-16, FR-17 |
| High | US-5 | Check Out Equipment | Staff | FR-1, FR-4, FR-10, FR-12, FR-13, FR-15, FR-16, FR-17 |
| High | US-6 | Return Equipment | Staff | FR-1, FR-4, FR-14, FR-15, FR-17 |
| Medium | US-7 | Cancel Reservation | Student, Faculty | FR-1, FR-4, FR-10, FR-11, FR-15, FR-17 |
| Medium | US-8 | View Reservations and Active Checkouts | Student, Faculty | FR-1, FR-2, FR-3, FR-13, FR-17 |
| Medium | US-9 | Update Equipment | Staff | FR-1, FR-3, FR-4, FR-5, FR-15, FR-17 |

---

## User Stories, Acceptance Criteria, and BDD Scenarios

### US-1: Add Equipment

**User Story**
As a staff member, I want to add new equipment to the system, so that students can have multiple choices of equipment to borrow.

**Acceptance Criteria**
1. Only authorized staff members (`STAFF` role) can add new equipment records.
2. Required equipment fields (such as name and type) must be provided and non-empty; otherwise the request is rejected and no record is created.
3. Newly added equipment is assigned an identifier, set to status `AVAILABLE` by default, and appears in inventory.
4. The system returns clear success or error feedback for every add attempt.

**BDD Scenarios**
```gherkin
Scenario: Successfully add equipment
  Given the staff member is authorized to manage (add equipment)
  And valid equipment information is provided to Staff
  When the staff member adds equipment
  Then a new record is created
  And the equipment status is set to AVAILABLE
  And the new equipment appears in inventory

Scenario: Add equipment with missing field
  Given the staff member is authorized to manage (add equipment)
  And the equipment name info is empty
  When the staff member tries to add the equipment
  Then the request is rejected
  And no equipment record is created

Scenario: Reject add equipment from unauthorized user
  Given a user with role STUDENT is logged in
  When the student attempts to add new equipment
  Then the request is rejected with an authorization error
  And no equipment record is created
```

### US-2: Search Equipment

**User Story**
As a student or faculty member, I want to search for equipment and filter the results by criteria such as equipment type or name, so that I can quickly find the specific items I need for my coursework or teaching.

**Acceptance Criteria**
1. The user can search the inventory using a keyword (such as equipment name or identifier) or filter by at least one criterion (such as equipment type or status).
2. The system returns a list of matching equipment records displaying key details including identifier, name, type, and current status.
3. If no equipment matches the search or filter criteria, the system returns an empty list with a clear message indicating no results were found.

**BDD Scenarios**
```gherkin
Scenario: Successfully search and filter equipment by type
  Given equipment items of type "CAMERA" and "LAPTOP" exist in the system
  When a user searches for equipment filtered by type "CAMERA"
  Then the system returns only the equipment items matching type "CAMERA"
  And each item displays its identifier, name, type, and status

Scenario: Search returns no matching results
  Given no equipment of type "PROJECTOR" exists in the system
  When a user searches for equipment filtered by type "PROJECTOR"
  Then the system returns an empty list
  And a message indicates that no matching equipment was found
```

### US-3: View Equipment Availability

**User Story**
As a student or faculty member, I want to view the current availability status of equipment items, so that I know whether an item can be reserved or checked out before making a request.

**Acceptance Criteria**
1. The system displays each equipment item's current status (`AVAILABLE`, `RESERVED`, `CHECKED_OUT`, or `MAINTENANCE`).
2. Items in the `AVAILABLE` state are clearly indicated as eligible for reservation or walk-in checkout.
3. Items in `RESERVED`, `CHECKED_OUT`, or `MAINTENANCE` states are clearly displayed as unavailable for new reservations.
4. Availability reflects real-time updates whenever a reservation, checkout, return, or maintenance change occurs.

**BDD Scenarios**
```gherkin
Scenario: View details of available equipment
  Given equipment "EQ-101" exists with status "AVAILABLE"
  When a user views the details or availability for "EQ-101"
  Then the system displays the status as "AVAILABLE"
  And indicates the equipment is eligible for reservation

Scenario: View details of unavailable equipment
  Given equipment "EQ-102" exists with status "CHECKED_OUT"
  When a user views the details or availability for "EQ-102"
  Then the system displays the status as "CHECKED_OUT"
  And indicates the equipment is currently unavailable for reservation
```

### US-4: Reserve Equipment

**User Story**
As an eligible student or faculty member, I want to reserve available equipment, so that I can guarantee it will be held for my academic use.

**Acceptance Criteria**
1. The user can submit a reservation request for an equipment item whose status is `AVAILABLE`.
2. The system verifies that the user has not exceeded the maximum allowed active reservations/checkouts for their role (Student or Faculty).
3. Upon successful validation, the system creates a new reservation record linked to the user and equipment.
4. The equipment status automatically updates from `AVAILABLE` to `RESERVED` so no other user can reserve it.
5. A confirmation notification is generated and sent to the user upon successful reservation.
6. If the equipment is unavailable or the user has reached their role's limit, the system rejects the request and returns a clear error message.

**BDD Scenarios**
```gherkin
Scenario: Successfully reserve available equipment
  Given equipment "EQ-101" is in status "AVAILABLE"
  And the student is below their maximum active reservation limit
  When the student submits a reservation request for "EQ-101"
  Then a reservation record is created for the student
  And the status of "EQ-101" updates to "RESERVED"
  And a reservation confirmation notification is generated

Scenario: Reject reservation when equipment is unavailable
  Given equipment "EQ-102" is in status "MAINTENANCE"
  And the student is below their maximum active reservation limit
  When the student attempts to reserve "EQ-102"
  Then the system rejects the reservation request
  And returns an error message indicating the equipment is unavailable
  And the status of "EQ-102" remains "MAINTENANCE"

Scenario: Reject reservation when user exceeds role reservation limit
  Given equipment "EQ-104" is in status "AVAILABLE"
  And the student has already reached the maximum active reservation limit for their role
  When the student attempts to reserve "EQ-104"
  Then the system rejects the reservation request
  And returns an error message indicating the reservation limit has been reached
  And the status of "EQ-104" remains "AVAILABLE"
```

### US-5: Check Out Equipment

**User Story**
As a staff member, I want to process equipment checkouts to eligible users, so that they can take the equipment out of the facility and the system tracks when it is due back.

**Acceptance Criteria**
1. The staff member can link the checkout to an existing valid reservation or process a walk-in checkout.
2. The system records and stores both the checkout date and the due date.
3. The equipment status automatically updates from `AVAILABLE` or `RESERVED` to `CHECKED_OUT`.
4. A confirmation notification is generated and sent to the user upon successful completion.
5. Only authorized staff members (`STAFF` role) can process checkouts, and the system rejects checkouts that would exceed the borrowing user's role limit or for unavailable equipment.

**BDD Scenarios**
```gherkin
Scenario: Successfully check out reserved equipment
  Given a valid reservation exists for equipment "EQ-101" by the student
  When authorized staff processes the checkout for "EQ-101"
  Then the equipment status updates to "CHECKED_OUT"
  And the checkout date and due date are recorded in the system
  And a checkout confirmation notification is generated

Scenario: Reject checkout when equipment is already checked out or under maintenance
  Given equipment "EQ-102" is in status "MAINTENANCE"
  When authorized staff attempts to check out equipment "EQ-102"
  Then the system rejects the checkout request
  And an error message is returned indicating the equipment is not available

Scenario: Reject checkout when user has reached their active checkout limit
  Given equipment "EQ-105" is in status "AVAILABLE"
  And Student 1 has already reached the maximum active checkout limit for their role
  When authorized staff attempts to check out equipment "EQ-105" to Student 1
  Then the system rejects the checkout request with a limit-reached error message
  And equipment "EQ-105" remains in status "AVAILABLE"
```

### US-6: Return Equipment

**User Story**
As a staff member, I want to process equipment returns, so that inventory records stay accurate, and items are made available for other users again.

**Acceptance Criteria**
1. The staff member locates the active checkout record using the equipment or checkout identifier.
2. The system marks the checkout record as successfully closed or returned.
3. The equipment status automatically updates back to `AVAILABLE`.
4. The user's active checkout count updates, freeing up their active limit.

**BDD Scenarios**
```gherkin
Scenario: Successfully process equipment return
  Given equipment "EQ-101" is currently in status "CHECKED_OUT"
  When authorized staff processes the return for "EQ-101"
  Then the equipment status updates back to "AVAILABLE"
  And the active checkout record is closed

Scenario: Reject return when equipment is already marked as available
  Given equipment "EQ-103" is already in status "AVAILABLE"
  When authorized staff attempts to process a return for "EQ-103"
  Then the system rejects the return request
```

### US-7: Cancel Reservation

**User Story**
As a student or faculty member, I want to cancel an eligible reservation, so that I can free up my reservation limit and make the equipment available for other users.

**Acceptance Criteria**
1. A user can cancel an active reservation that belongs to them.
2. When a reservation is canceled, the equipment status is updated from `RESERVED` back to `AVAILABLE`.
3. Canceling a reservation reduces the user's active reservation count toward their role limit.
4. The system rejects attempts to cancel a reservation that does not exist, belongs to another user, or has already been checked out, leaving the reservation and equipment state unchanged.
5. The system provides clear success or error feedback for every cancellation attempt.

**BDD Scenarios**
```gherkin
Scenario: Successfully cancel an eligible reservation
  Given Student 1 has an active reservation for equipment 101
  And equipment 101 currently has status RESERVED
  When Student 1 cancels the reservation for equipment 101
  Then the reservation is canceled
  And equipment 101 status is updated to AVAILABLE
  And Student 1's active reservation count decreases by 1

Scenario: Attempt to cancel equipment that is already checked out
  Given equipment 101 has already been checked out to Student 1 (CHECKED_OUT)
  When Student 1 attempts to cancel the reservation for equipment 101
  Then the system rejects the cancellation with a clear error message
  And the checkout record and equipment status remain unchanged

Scenario: Attempt to cancel another user's reservation
  Given Student 2 has an active reservation for equipment 105
  When Student 1 attempts to cancel Student 2's reservation
  Then the system rejects the request with an error message
  And Student 2's reservation and equipment 105 status remain unchanged
```

### US-8: View Reservations and Active Checkouts

**User Story**
As a student or faculty member, I want to view my current reservations and active checkouts so that I can keep track of the equipment I have reserved or borrowed and when it's due back.

**Acceptance Criteria**
1. The system displays only the requesting user's own current reservations and active checkouts.
2. Displayed records include relevant equipment details (identifier, name, type, and status).
3. Active checkouts include the recorded checkout date and due date.

**BDD Scenarios**
```gherkin
Scenario: User has active reservations and checkouts
  Given Student 1 has an active reservation for equipment 101
  And Student 1 has an active checkout for equipment 102
  When Student 1 requests to view their reservations and checkouts
  Then the system displays the reservation for equipment 101
  And the system displays the active checkout for equipment 102 along with its checkout date and due date

Scenario: User has no active reservations or checkouts
  Given Student 1 has no current reservations and no active checkouts
  When Student 1 requests to view their reservations and checkouts
  Then the system returns an empty list with a message indicating there is no current activity
```

### US-9: Update Equipment

**User Story**
As a staff member at OU, I want to update existing equipment information, so that the equipment inventory remains accurate and up to date.

**Acceptance Criteria**
1. Only authorized staff members (`STAFF` role) can update existing equipment records.
2. Staff can update equipment details (such as name and type) as well as equipment status (`AVAILABLE`, `RESERVED`, `CHECKED_OUT`, or `MAINTENANCE`).
3. Updating an equipment item's status to `MAINTENANCE` immediately makes it unavailable for reservation or checkout.
4. Attempts to update non-existent equipment or requests from unauthorized users are rejected with a clear error message, leaving inventory unchanged.

**BDD Scenarios**
```gherkin
Scenario: Successfully update equipment
  Given an equipment exists in the system
  And staff is authorized to manage the equipment
  When the staff member updates the equipment information
  Then updated information is saved
  And the equipment inventory reflects the change

Scenario: Successfully update equipment status
  Given an equipment exists in the system
  And staff is authorized to manage the equipment
  When the staff member updates the equipment status to "MAINTENANCE"
  Then the status of the equipment becomes "MAINTENANCE"
  And the equipment is no longer available for reservation or checkout

Scenario: Update a non-existent equipment
  Given an equipment doesn't exist in the system
  And staff is authorized to manage the equipment
  When the staff member attempts to update the equipment information
  Then the request is rejected
  And no equipment is updated
```
