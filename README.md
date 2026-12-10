# CSI 3370 Course Project: Campus Equipment Reservation and Checkout System

This is a Campus Equipment Reservation and Checkout System built with Java and Spring Boot. The system allows university users (Students and Faculty) to search for equipment, view availability, make and cancel reservations, and view their active reservations and checkouts. Staff/administrators can manage equipment records and process checkouts and returns.

## Tech Stack and Prerequisites

- Java 17+
- Apache Maven 3.9+
- Spring Boot 3.5.0 (Web)
- JUnit 5 and Mockito
- JaCoCo 0.8.13

## Build, Run, and Test

Compile the project:
```bash
mvn compile
```

Start the REST API server (runs on `http://localhost:8080`):
```bash
mvn spring-boot:run
```

Run the JUnit 5 and Mockito unit tests and generate the JaCoCo coverage report:
```bash
mvn test
```

After running `mvn test`, the generated coverage report is available at `target/site/jacoco/index.html` (a committed snapshot is also included in `docs/jacoco-report/index.html`).

## Seeded Sample Data

The in-memory repositories load sample records on startup so endpoints can be tested immediately without external database setup.

**Users** (configured active limits in `src/main/resources/application.properties`: Student = 3, Faculty = 5):
- `1`: Alex Student (`STUDENT`)
- `2`: Dr. Sarah Faculty (`FACULTY`)
- `3`: Sam Staff (`STAFF`)

**Equipment:**
- `101`: Canon EOS R50 (`CAMERA`, `AVAILABLE`)
- `102`: Dell XPS 15 (`LAPTOP`, `MAINTENANCE`)
- `103`: Epson PowerLite Projector (`PROJECTOR`, `AVAILABLE`)
- `104`: MacBook Pro 14 (`LAPTOP`, `AVAILABLE`)

## Quick API Examples

List or filter equipment:
```bash
curl http://localhost:8080/api/equipment
curl "http://localhost:8080/api/equipment?type=CAMERA"
```

Reserve available equipment (Student `1` reserving item `101`):
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "equipmentId": 101}'
```

Check out equipment as Staff (`staffId: 3`):
```bash
curl -X POST http://localhost:8080/api/checkouts \
  -H "Content-Type: application/json" \
  -d '{"staffId": 3, "userId": 1, "equipmentId": 101}'
```

Process a return as Staff (`staffId: 3`):
```bash
curl -X PUT "http://localhost:8080/api/checkouts/1/return?staffId=3"
```

See [docs/architecture-and-api.md](docs/architecture-and-api.md) for the complete endpoint list, status codes, and JSON examples.

## Project Documentation and Deliverables

- **Requirements, Product Backlog, User Stories, and BDD:** [docs/requirements-and-bdd.md](docs/requirements-and-bdd.md)
- **Architecture and REST API Design:** [docs/architecture-and-api.md](docs/architecture-and-api.md)
- **UML and Architecture Diagrams:**
  - [Use Case Diagram](docs/diagrams/use-case-diagram.png)
  - [Class Diagrams (Domain, Services/Repositories, Controllers)](docs/diagrams/class-diagrams.pdf)
  - [Sequence Diagram: Reserve Equipment](docs/diagrams/sequence-reserve.png)
  - [Sequence Diagram: Check Out Equipment](docs/diagrams/sequence-checkout.png)
  - [Activity Diagram: Equipment Checkout](docs/diagrams/activity-checkout.png)
  - [Layered Architecture Diagram](docs/diagrams/architecture_diagram.png)
- **Unit Test Coverage (JaCoCo):** [docs/jacoco-report/index.html](docs/jacoco-report/index.html) (33 tests passing; 97.1% instruction / 97.3% line coverage on `service`, 100% on `model`, `config`, and `exception`)
- **Final Project Report:** [docs/finalrep.md](docs/finalrep.md)
