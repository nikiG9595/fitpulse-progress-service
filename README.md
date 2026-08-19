# FitPulse Progress Service

Standalone Spring Boot REST microservice for the FitPulse project.

## Tech stack

- Java 21
- Spring Boot 3.4.0
- Maven
- Spring Web
- Spring Data JPA
- Jakarta Validation
- MySQL
- JUnit 5 / Mockito / MockMvc
- JaCoCo

## Purpose

The service stores member progress independently from the main FitPulse database. The main application should consume this API through a Spring Cloud OpenFeign client.

## Domain entity

`ProgressRecord`

Fields:

- `id` - UUID primary key
- `userId` - UUID of the FitPulse user
- `weight`
- `bodyFatPercentage`
- `recordedAt`
- `note`
- `createdAt`
- `updatedAt`

## REST API

### Create progress record

`POST /api/progress`

Example body:

```json
{
  "userId": "4b7ae01c-cac3-4fe5-b423-d517ca9b36b0",
  "weight": 82.50,
  "bodyFatPercentage": 18.20,
  "recordedAt": "2026-08-19",
  "note": "Weekly check"
}
```

### Update progress record

`PUT /api/progress/{id}`

### Delete progress record

`DELETE /api/progress/{id}`

### Get user progress

`GET /api/progress/user/{userId}`

## Database

The service uses a separate MySQL database:

`fitpulse_progress`

Default local configuration:

- Port: `8081`
- Database user: `root`
- Database password: empty by default; set `PROGRESS_DB_PASSWORD` for your local MySQL user

Configuration can be overridden using:

- `PROGRESS_DB_URL`
- `PROGRESS_DB_USERNAME`
- `PROGRESS_DB_PASSWORD`

## Run

```bash
mvn spring-boot:run
```

The service starts at:

`http://localhost:8081`

## Tests

Run:

```bash
mvn test
```

JaCoCo report is generated under:

`target/site/jacoco/index.html`

Included test types:

- Unit test: `ProgressRecordServiceImplTest`
- Integration test: `ProgressRecordRepositoryIntegrationTest`
- API test: `ProgressRecordControllerApiTest`

## Main FitPulse integration

The next step is to add Spring Cloud OpenFeign to the main FitPulse application and create a client that invokes this service on port `8081`.
