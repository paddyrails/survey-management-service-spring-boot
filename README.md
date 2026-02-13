# Survey Management Service

A Spring Boot microservice for managing surveys with JWT authentication, Apache Kafka event publishing, and Oracle database.

## Technology Stack

- **Java 21** - Latest LTS version
- **Spring Boot 3.2** - Framework
- **Spring Security** - JWT-based authentication
- **Spring Data JPA** - Database access with Hibernate
- **Apache Kafka** - Event streaming
- **Oracle Database** - Persistence
- **MapStruct** - DTO mapping
- **Lombok** - Boilerplate reduction
- **SpringDoc OpenAPI** - API documentation

## Features

- ✅ CRUD operations for Surveys and Questions
- ✅ Survey lifecycle management (Draft → Published → Closed → Archived)
- ✅ JWT authentication with role-based access control
- ✅ Event publishing to Kafka topics
- ✅ Pagination and search
- ✅ Input validation
- ✅ Global exception handling
- ✅ Health checks
- ✅ Docker support

## Prerequisites

- Java 21+
- Maven 3.8+
- Docker & Docker Compose (for local development)

## Quick Start

### Option 1: Using Docker Compose (Recommended)

```bash
# Start all services (Oracle, Kafka, Survey Service)
docker-compose up -d

# View logs
docker-compose logs -f survey-service

# Stop all services
docker-compose down
```

### Option 2: Local Development

1. **Start Oracle Database:**
```bash
docker run -d --name oracle-db \
  -p 1521:1521 \
  -e ORACLE_PASSWORD=oracle123 \
  -e APP_USER=survey_user \
  -e APP_USER_PASSWORD=survey_password \
  gvenzl/oracle-free:23-slim
```

2. **Start Kafka:**
```bash
docker run -d --name kafka \
  -p 9092:9092 \
  -e KAFKA_ZOOKEEPER_CONNECT=localhost:2181 \
  confluentinc/cp-kafka:7.5.0
```

3. **Run the application:**
```bash
./mvnw spring-boot:run
```

## API Endpoints

### Surveys

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/v1/surveys` | Create survey | ADMIN, SURVEY_CREATOR |
| GET | `/api/v1/surveys` | List all surveys | Authenticated |
| GET | `/api/v1/surveys/{id}` | Get survey by ID | Authenticated |
| PUT | `/api/v1/surveys/{id}` | Update survey | ADMIN, SURVEY_CREATOR |
| DELETE | `/api/v1/surveys/{id}` | Delete survey | ADMIN |
| POST | `/api/v1/surveys/{id}/publish` | Publish survey | ADMIN, SURVEY_CREATOR |
| POST | `/api/v1/surveys/{id}/close` | Close survey | ADMIN, SURVEY_CREATOR |

### Questions

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/v1/surveys/{id}/questions` | Add question | ADMIN, SURVEY_CREATOR |
| DELETE | `/api/v1/surveys/{id}/questions/{qid}` | Remove question | ADMIN, SURVEY_CREATOR |

## API Documentation

Swagger UI: http://localhost:8081/api/swagger-ui.html

## Kafka Topics

| Topic | Event Type | Description |
|-------|------------|-------------|
| `survey-events` | All events | Aggregated topic for all survey events |
| `survey-created` | SurveyCreatedEvent | Published when a survey is created |
| `survey-published` | SurveyPublishedEvent | Published when a survey is published |
| `survey-deleted` | SurveyDeletedEvent | Published when a survey is deleted |

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `ORACLE_HOST` | Oracle database host | localhost |
| `ORACLE_PORT` | Oracle database port | 1521 |
| `ORACLE_SERVICE` | Oracle service name | XEPDB1 |
| `ORACLE_USERNAME` | Database username | survey_user |
| `ORACLE_PASSWORD` | Database password | survey_password |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka bootstrap servers | localhost:9092 |
| `JWT_SECRET` | JWT signing secret | (required) |

## Testing

### Generate JWT Token (for testing)

```java
// Use JwtTokenProvider to generate tokens
String token = jwtTokenProvider.generateToken(
    "user-123",
    "user@example.com",
    List.of("ADMIN", "SURVEY_CREATOR")
);
```

### Sample API Requests

**Create Survey:**
```bash
curl -X POST http://localhost:8081/api/v1/surveys \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Customer Feedback Survey",
    "description": "Help us improve our services",
    "questions": [
      {
        "text": "How satisfied are you?",
        "type": "RATING",
        "isRequired": true
      }
    ]
  }'
```

**Publish Survey:**
```bash
curl -X POST http://localhost:8081/api/v1/surveys/{id}/publish \
  -H "Authorization: Bearer <token>"
```

## Project Structure

```
src/main/java/com/surveyplatform/surveymanagement/
├── config/           # Configuration classes
├── controller/       # REST controllers
├── domain/
│   ├── entity/       # JPA entities
│   ├── enums/        # Enumerations
│   └── event/        # Kafka events
├── dto/
│   ├── request/      # Request DTOs
│   └── response/     # Response DTOs
├── exception/        # Custom exceptions & handlers
├── mapper/           # MapStruct mappers
├── repository/       # JPA repositories
├── security/         # JWT authentication
└── service/          # Business logic
```

## License

MIT License
