# Campus Equipment Reservation and Checkout System - Michael, Alan, Madhumita, Maylad
## CSI 3370 - Software Engineeering and Practice
### Final Project Report - Fall 2026

## 1. Project Overview

The Campus Equipment Reservation and Checkout System was devoloped to make or simplify the the processs of reserving, borrowing, and returning college equipment. The system can allow students and faculty to search equipment, view equipment, and view their curreent reservations and active checkouts.

Staff members in the system are resposonsible for managing the equipment inventory, adding and updating the equipment, processing returns, and checkouts, and processing returns. This system enforces borrowing limits, prevents invalid reservations, updates equipment availability, and generate notifications following successful reservations and checkouts.

The purpose of our project was to develop a working application while also applying the software engineering principles that were covered throughout the semester. 

## 2. Project Requirements

### Functional Requirements

Our system was devoloped to adress the following functional requirements:

- FR-1: User and role support.
- FR-2: View user reservations and active checkouts.
- FR-3: Maintain equipment information.
- FR-4: Support equipment statuses.
- FR-5: Allow authorized staff to add and update equipment.
- FR-6: Search and filter equipment
- FR-7: View equipment availability.
- FR-8: Create equipment reservations.
- FR-9: Prevent invalid reservations.
- FR-10: Enforce confirgurable borrowing limits.
- FR-11: Cancel eligible reservations. 
- FR-12: Process equipment checkouts.
- FR-13: Record checkouts and due dates.
- FR-14: Process equipment returns. 
- FR-15: Update equipment availability.
- FR-16: Generate reservation and checkout notifications.
- FR-17: Expose system operations through a REST API.

## Non-Functional Requirements

Our system was designed to support six non-functional requirements:

- Maintainability: Business logic is seperated from controllers and data storage.
- Testability: Service-layer functionality can be tested without a live database.
- Modularity: Components have clear responsibilities and use interfaces
- Usability: REST API provides clear success and error messages.
- Reliability: Invalid operations are rejected without leaving inconsistent records. 
- Code Quality: The implementations uses enscapulation, meanining names for the system, and and oragnized packages withing our file.

The complete requirements, product backlog, user stories, acceptance criteria, and BDD scenarios are documented in [Requirements and BDD](requirements-and-bdd.md).

## 3. Technologies Used
Technology | Purpose 
----------------------------------------------
Java 21 | Programming Language 
Spring Boot 3.5.0 | REST API and dependency injection
JUnit 5 | Unit testing
Mockito | Mocking dependencies 
Maven | Dependency management and project builds
JaCoco 0.8.13 | Measuring test coverage
GitHub| Version control and team collaboration
ConcurrentHashMap | In-memory data storage.

The application conatins 33 main java source files and four unit test classes. 

## 4. Software Architecture 

Our application follows a layered software architecture that seperates responsibilities between controllers, services, repository interfaces, repository implmentations, and data storage.

Our application uses base package 'com.campus.equipment'.

Packages | Responsibility 
----------------------------------------------
model | Domain classes / enumerations
exception | Custom exceptions
config | Confirgurable borrowing limits
controller | REST API endpoints 
service | Business logic / notications 
repository | Repository interfaces / implementations 

System follows this architecture:

Client / REST API -> Controller Layer -> Service Layer -> Repository Interfaces -> Repository Implementations -> In-Memory Storage

Controller layer receives HTTP requests and can delegate operations in the service layer infrastructure. Service layer then performs validation and enforces business rules. Repository interfaces also seperate the service layer from concrete storage implmentations.

Seperation in our system improves maintainability, modularity, and testability.

![Architecture Diagram](diagrams/architecture_diagram.png)

Additional architecture details are available in [Architecture and REST API Design](architecture-and-api.md).

## 5. System Design and Design Decisions 

### 5.1 Domain Model
The System contains an abstract User class with three subclasses:
- Student
- Faculty
- Staff

These classes represent UML generalization. Each user also contains a Role enumeration to support role based validation.

The remaining domain classes are:
- Equipment
- Reservation
- Checkout

The System uses enumerations to represent equipment, reservations, and checkout statuses.
| Enumeration | Values |
|---|---|
| EquipmentStatus | AVAILABLE, RESERVED, CHECKED_OUT, MAINTENANCE |
| ReservationStatus | ACTIVE, CANCELLED, COMPLETED |
| CheckoutStatus | ACTIVE, RETURNED |

These enumerations provide consistent state values throughout the application.

### 5.2 Repository Interfaces

Repository interfaces separate business logic from data storage.

| Interface | Implementation |
|---|---|
| IUserRepository | DatabaseUserRepository |
| IEquipmentRepository | DatabaseEquipmentRepository |
| IReservationRepository | DatabaseReservationRepository |
| ICheckoutRepository | DatabaseCheckoutRepository |
| INotificationService | ConsoleNotificationService |

The concrete implementations use UML interface realization relationships.

The DatabaseUserRepository contains three seeded users:

- Student: ID 1
- Faculty: ID 2
- Staff: ID 3

The DatabaseEquipmentRepository contains seeded equipment with IDs 101 through 104.

### 5.3 Dependency Injection and SOLID Principles

The system uses constructor-based dependency injection in EquipmentService, ReservationService, and CheckoutService.

Instead of creating concrete repository objects directly inside the service classes, services receive their dependencies through interfaces.

This design supports the Dependency Inversion Principle by reducing coupling between the business logic and repository implementations.

The system also applies the Single Responsibility Principle by separating controller, service, repository, and domain responsibilities.

Separate repository interfaces support the Interface Segregation Principle by providing focused operations for each repository.

The abstract User class and its subclasses support the Liskov Substitution Principle by allowing services to work with different user types through the shared User abstraction.

These design decisions allow service-layer functionality to be tested independently using Mockito.

### 5.4 Borrowing Limits

The application uses RoleLimitConfig to load configurable borrowing limits from application.properties.

| User Role | Maximum Active Reservations and Checkouts |
|---|---:|
| Student | 3 |
| Faculty | 5 |

The combined borrowing limit is calculated by adding a user's active reservations and active checkouts.

New reservations and walk-in checkouts are rejected when the user reaches or exceeds the configured limit.

When a user checks out equipment they have already reserved, the reservation is marked as COMPLETED. This prevents the same equipment from being counted twice against the borrowing limit.

### 5.5 Equipment Loan Durations

CheckoutService contains a private calculateDueDate method that determines the loan duration based on the equipment type.

| Equipment Type | Loan Duration |
|---|---|
| Camera | 3 days |
| Projector | 3 days |
| Laptop | 14 days |
| Other equipment | 7 days |

The system records the checkout date and calculates the appropriate due date.

### 5.6 Staff Authorization

Only users with Role.STAFF are permitted to perform administrative equipment operations.

These operations include:

- Adding equipment.
- Updating equipment.
- Processing equipment checkouts.
- Processing equipment returns.

Unauthorized operations are rejected through service-layer validation.

### 5.7 Notifications

Successful reservations and checkouts generate notifications through INotificationService.

ConsoleNotificationService implements this interface and logs notification messages to the console.

The notification interface allows the notification implementation to be replaced in the future without changing the main service-layer logic.

## 6. UML Diagrams

The project includes UML diagrams that represent the structure and behavior of the application.

| Diagram | Purpose |
|---|---|
| Use Case Diagram | Represents the actors and supported system operations |
| Class Diagram | Represents classes, attributes, methods, interfaces, and relationships |
| Reserve Equipment Sequence Diagram | Represents interactions during the reservation process |
| Checkout Equipment Sequence Diagram | Represents interactions during the checkout process |
| Checkout Activity Diagram | Represents checkout workflow and decision points |
| Architecture Diagram | Represents the system layers and their responsibilities |

The diagrams are available in the following files:

- [Use Case Diagram](diagrams/use-case-diagram.png)
- [Class Diagrams](diagrams/class-diagrams.pdf)
- [Reserve Equipment Sequence Diagram](diagrams/sequence-reserve.png)
- [Checkout Equipment Sequence Diagram](diagrams/sequence-checkout.png)
- [Checkout Activity Diagram](diagrams/activity-checkout.png)
- [Architecture Diagram](diagrams/architecture_diagram.png)

The UML diagrams provide a reference for the implementation and help maintain consistency between the requirements, design, and Java code.

## 7. REST API Design
The application exposes major system operations through REST API endpoints using Spring Boot.

The system contains three main REST controllers.

| Controller | Base Endpoint |
|---|---|
| EquipmentController | /api/equipment |
| ReservationController | /api/reservations |
| CheckoutController | /api/checkouts |

EquipmentController handles equipment search, availability, and administration.

ReservationController handles reservation operations and contains the nested ReservationRequest record.

CheckoutController handles checkout and return operations and contains the nested CheckoutRequest record.

The REST API uses consistent resource naming, appropriate HTTP methods, JSON request and response data, and query parameters such as `?type=...` and `?userId=...`.

Equipment returns are handled through `PUT /api/checkouts/{id}/return`.

### Exception Handling

GlobalExceptionHandler uses the Spring Boot @RestControllerAdvice annotation to provide centralized exception handling.

| Exception | HTTP Status |
|---|---|
| IllegalArgumentException | 400 Bad Request |
| UnauthorizedActionException | 403 Forbidden |
| ResourceNotFoundException | 404 Not Found |
| InvalidOperationException | 409 Conflict |

InvalidOperationException extends IllegalStateException.

Error responses use a consistent JSON structure containing status, error, and message fields.

The complete endpoint definitions and representative request and response examples are available in [Architecture and REST API Design](architecture-and-api.md).

## 8. Unit Testing and Code Coverage

### 8.1 Unit Testing

The application uses JUnit 5 and Mockito to test domain classes and service-layer business logic.

The tests follow the Arrange-Act-Assert structure and use Mockito methods such as when().thenReturn() and verify() to control dependency behavior and verify expected interactions.

The four unit test classes are:

- DomainModelTest
- EquipmentServiceTest
- ReservationServiceTest
- CheckoutServiceTest

The tests cover successful operations, unsuccessful operations, business-rule validation, and repository interactions without requiring a live database.

The reported result of running `mvn test` was 33 passing tests out of 33.

| Test Result | Total |
|---|---:|
| Total Tests | 33 |
| Passed | 33 |
| Failed | 0 |
| Success Rate | 100% |

### 8.2 JaCoCo Code Coverage

JaCoCo 0.8.13 was used to measure code coverage. The project requires at least 80% coverage of the core business logic, particularly the service and domain classes.

| Package | Instruction Coverage | Line Coverage | Branch Coverage |
|---|---:|---:|---:|
| model | 100% (318/318) | 100% (97/97) | 87.5% |
| config | 100% (29/29) | 100% (11/11) | 100% |
| exception | 100% (12/12) | 100% (6/6) | Not specified |
| service | 97.1% (671/691) | 97.3% (144/148) | Not specified |

The model and service packages exceed the required 80% instruction and line coverage threshold.

The four uncovered service lines belong to ConsoleNotificationService because notification dependencies are mocked during service-layer testing.

The complete generated coverage report is available in the [JaCoCo Coverage Report](jacoco-report/index.html).

## 9. System Limitations

The application can implement the major equipment reservation and check out operations, but there still remains several limitations in the current implementation.

### In-Memory Storage
- The implementations in repository use ConcurrentHashMap for storage of memory inside the application. When the application restarts, the data is lost. As of now, JPA (or SQL in the future) is used for the current storage implementation and we’re replacing, with the repository interfaces providing a function.

### Authentication
- There is no full login system or JWT authentication contained in this system. API requests for role and ownership validation are the only way to get user IDs and staff IDs passed. You cannot authenticate the caller’s identity with these checks alone.

### Notifications
- Instead of sending notifications through an actual email service, they are logged to the console.

### User Interface
- There is no frontend web interface in this application. The system functionality is shown through REST API endpoints and JSON responses.

### Automated Scheduling
- There are a few limitations in this system that provide opportunities for future development, such as that this system doesn’t automate overdue fees or reservation expiration scheduling.

## 10. Lessons Learned

- In this project, our group used software engineering principles to complete these applications. These principles include design implementation and testing the application.
- We showed the importance of creating clear requirements before beginning implementation through this project. What assisted our group in defining the expected behavior of the system were the user stories, acceptance criteria and BDDD scenarios.
- With the help of UML diagrams, our group was able to present the responsibilities and relationships between classes before we began our development.
- Layered architecture and constructor-based dependency injection showed how separating responsibilities and reducing coupling can make code more maintainable and testable.
- Unit testing with JUnit and Mockito showed how concrete repository implementations isn't needed for business rules to be verified.
- The need for communication, version control, naming consistency and documentation vs implementation consistency was also reinforced by working as a group.

## 11. Conclusion

- Campus Equipment Reservation and Checkout System provides REST application for equipment reservation, checkouts, returns and inventory management.
- Java, Spring Boot, layered architecture, repository interfaces, dependency injection and object oriented design principles are used in the application.
- The 33 passing unit tests and JaCoCo coverage results show that the core business logic is above the required 80% instruction and line coverage threshold.
- The application has limitations (persistent storage, authentication, notifications and user interface) but its modularity sets the stage for improvements in the future.
- Overall, the project shows requirements, design, implementation and testing phases of are used throughout software development.
