# Arcane Academy - Java Backend

Production-ready Java microservices backend for Arcane Academy, built with Spring Boot 3.2 and Spring Cloud.

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                       API Gateway (8080)                      │
│               Spring Cloud Gateway + JWT Auth                 │
└─────────────────────────┬────────────────────────────────────┘
                          │
          ┌───────────────┼───────────────┐
          │               │               │
          ▼               ▼               ▼
   ┌────────────┐  ┌────────────┐  ┌────────────┐
   │Auth Service│  │User Service│  │Grading Svc │
   │   (8081)   │  │   (8082)   │  │   (8083)   │
   └─────┬──────┘  └─────┬──────┘  └─────┬──────┘
         │               │               │
         └───────────────┼───────────────┘
                         │
         ┌───────────────┼───────────────┐
         │               │               │
         ▼               ▼               ▼
   ┌──────────┐    ┌──────────┐    ┌──────────┐
   │PostgreSQL│    │ RabbitMQ │    │  Redis   │
   └──────────┘    └──────────┘    └──────────┘
```

## Tech Stack

| Component | Technology |
|-----------|------------|
| Framework | Spring Boot 3.2 |
| Gateway | Spring Cloud Gateway |
| Database | Spring Data JPA + PostgreSQL |
| Security | Spring Security + JWT |
| Messaging | Spring AMQP (RabbitMQ) |
| Caching | Spring Data Redis |
| Build | Maven (multi-module) |
| Runtime | Java 17 |
| Containers | Docker + Docker Compose |

## Project Structure

```
BackendJava/
├── common/              # Shared library (DTOs, exceptions, JWT)
├── api-gateway/         # Spring Cloud Gateway
├── auth-service/        # Authentication & registration
├── user-service/        # User profile management
├── grading-service/     # Assignments & grading
├── docker-compose.yml   # Container orchestration
└── pom.xml              # Parent POM
```

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### Run with Docker

```bash
# Copy environment file
cp .env.example .env

# Build and start all services
docker-compose up --build

# Or run in detached mode
docker-compose up -d --build
```

### Run Locally (Development)

```bash
# Start infrastructure only
docker-compose up postgres redis rabbitmq -d

# Build all modules
mvn clean install -DskipTests

# Run each service in separate terminals
cd auth-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
cd grading-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

## API Endpoints

### Via Gateway (port 8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT |
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user profile |
| POST | `/api/grading/assignments` | Create assignment |
| GET | `/api/grading/assignments` | Get assignments |
| POST | `/api/grading/submissions` | Submit assignment |
| GET | `/api/grading/submissions/pending` | Get pending submissions |
| POST | `/api/grading/submissions/{id}/grade` | Grade submission |

### Direct Service Access

- Auth Service: `http://localhost:8081/auth/*`
- User Service: `http://localhost:8082/users/*`
- Grading Service: `http://localhost:8083/*`

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| POSTGRES_USER | postgres | Database username |
| POSTGRES_PASSWORD | password | Database password |
| POSTGRES_DB | arcane_db | Database name |
| JWT_SECRET | supersecretkey... | JWT signing key |
| RABBITMQ_USER | guest | RabbitMQ username |
| RABBITMQ_PASSWORD | guest | RabbitMQ password |

## API Documentation

Each service exposes Swagger UI:
- Auth: http://localhost:8081/swagger-ui.html
- User: http://localhost:8082/swagger-ui.html
- Grading: http://localhost:8083/swagger-ui.html

## Health Checks

- Gateway: http://localhost:8080/actuator/health
- Auth: http://localhost:8081/actuator/health
- User: http://localhost:8082/actuator/health
- Grading: http://localhost:8083/actuator/health

## Message Queues

| Queue | Producer | Consumer | Event |
|-------|----------|----------|-------|
| user.registered.queue | Auth Service | User Service | User registration |
| grading.queue | Grading Service | Grading Service | Async grading |

## Best Practices Applied

- ✅ MVC architecture (Controller → Service → Repository)
- ✅ DTO pattern (separate from entities)
- ✅ Global exception handling (`@ControllerAdvice`)
- ✅ Input validation (`@Valid` + Jakarta Validation)
- ✅ BCrypt password hashing
- ✅ JWT authentication with role-based access
- ✅ Async processing via RabbitMQ
- ✅ Redis rate limiting
- ✅ Multi-stage Docker builds
- ✅ Health check endpoints
- ✅ OpenAPI/Swagger documentation
- ✅ Structured logging with SLF4J

## License

MIT
