# FitPulse Progress Service

## Overview

**FitPulse Progress Service** is an independent Spring Boot REST microservice that is part of the **FitPulse** fitness management system.

The service is responsible for storing and managing users' fitness progress records independently from the Main FitPulse application.

The Main Application communicates with this service through **Spring Cloud OpenFeign**.

---

## GitHub Repositories

### Main FitPulse Application

https://github.com/nikiG9595/FitPulse

### Progress REST Microservice

https://github.com/nikiG9595/fitpulse-progress-service

---

## Technology Stack

- Java 21
- Spring Boot 3.4.0
- Spring Web / REST
- Spring Data JPA
- Hibernate
- Jakarta Bean Validation
- MySQL
- Maven
- JUnit 5
- Mockito
- MockMvc
- H2 for testing
- JaCoCo

---

## Running the Service

### Requirements

Before starting the service, make sure you have:

- Java 21+
- Maven
- MySQL

The Progress Service uses a separate MySQL database from the Main FitPulse application.

Database:

```text
fitpulse_progress
```

The service runs on:

```text
http://localhost:8081
```

Start the Progress Service before using the **My Progress** functionality in the Main FitPulse application.

The Main Application runs separately on:

```text
http://localhost:8080
```

---

## Database Configuration

The Progress Service uses its own MySQL database:

```text
fitpulse_progress
```

Database connection settings are configured in:

```text
src/main/resources/application.properties
```

The current database credentials are intended for local development and easier project evaluation.

Externalized secret management through environment variables, secret managers, Docker secrets, or similar mechanisms is outside the scope of the project requirements.

For a production environment, database credentials should be externalized and should not be stored directly in the application's source code.

---

## Domain Model

The Progress Service manages the following domain entity:

### ProgressRecord

Each progress record represents a fitness measurement belonging to a FitPulse user.

The entity uses a **UUID** primary key and contains information including:

- User ID
- Weight
- Body fat percentage
- Recording date
- Note
- Creation timestamp
- Update timestamp

Progress data is stored independently from the Main FitPulse database.

---

## REST API

The service exposes REST endpoints used by the Main FitPulse application.

### Create Progress Record

```http
POST /api/progress
```

Creates a new fitness progress record.

### Update Progress Record

```http
PUT /api/progress/{id}
```

Updates an existing progress record.

### Delete Progress Record

```http
DELETE /api/progress/{id}
```

Deletes an existing progress record.

### Get User Progress

```http
GET /api/progress/user/{userId}
```

Returns the progress history for a specific FitPulse user.

The Main Application consumes these endpoints through **Spring Cloud OpenFeign**.

Users do not need to interact directly with the REST API. Progress records are managed through the **My Progress** section of the Main FitPulse web interface.

---

## Validation

The Progress Service uses Jakarta Bean Validation for incoming data.

Validation ensures that invalid progress records are rejected before they are persisted.

Additional business and data-integrity rules are handled in the service and persistence layers.

---

## Error Handling

The service implements centralized REST exception handling.

Invalid requests return structured HTTP error responses instead of exposing internal stack traces, SQL messages, or database constraint details.

The service handles cases such as:

- Invalid request data
- Malformed UUID values
- Missing progress records
- Data integrity conflicts

---

## Logging

Meaningful state-changing operations are logged, including:

- Progress record creation
- Progress record update
- Progress record deletion

Sensitive information is not intentionally written to application logs.

---

## Testing

The Progress Service contains automated tests covering the REST, service, repository, validation, and persistence layers.

The test suite includes:

- Unit tests
- Controller / API tests
- Repository tests
- Integration tests
- Validation and error-handling tests

**JaCoCo** is configured for test coverage reporting.

Run the complete verification with:

```bash
mvn clean verify
```

The generated HTML coverage report can be found at:

```text
target/site/jacoco/index.html
```

---

## Integration with FitPulse

The Progress Service is designed to run together with the Main FitPulse application.

The architecture is:

```text
User
  │
  ▼
FitPulse Main Application
http://localhost:8080
  │
  │ Spring Cloud OpenFeign
  ▼
FitPulse Progress Service
http://localhost:8081
  │
  ▼
MySQL
fitpulse_progress
```

The Main Application provides the web interface and security context, while this microservice is responsible for the persistence and management of fitness progress data.

Both `MEMBER` and `ADMIN` users can manage **their own personal progress** through the Main Application. Access to another user's personal progress is prevented by the Main Application's ownership checks.

---

## Main Project Documentation

For complete documentation of the FitPulse system, including:

- Application architecture
- Main domain model
- Security and roles
- Membership management
- Gym class management
- Workout bookings
- Scheduling
- Caching
- Validation
- Testing
- Initial ADMIN setup
- Running both applications

see the Main FitPulse repository:

https://github.com/nikiG9595/FitPulse

---
