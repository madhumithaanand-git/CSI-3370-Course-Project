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

