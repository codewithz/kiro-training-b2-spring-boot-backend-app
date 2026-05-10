# Spring Boot Backend App

A Spring Boot 3.2 REST API backed by PostgreSQL, providing user registration and inventory management.

## Tech Stack

| Layer      | Technology                        |
|------------|-----------------------------------|
| Language   | Java 17                           |
| Framework  | Spring Boot 3.2.x                 |
| Database   | PostgreSQL 15+                    |
| ORM        | Spring Data JPA / Hibernate       |
| Messaging  | Amazon SQS (AWS SDK v2)           |
| API Docs   | SpringDoc OpenAPI (Swagger UI)    |
| Build      | Maven 3.9+                        |

## Running Locally

```bash
./mvnw spring-boot:run
```

Swagger UI is available at `http://localhost:8080/swagger-ui.html` once the application is running.

## API Endpoints

### Users

| Method | Path                        | Status | Description                          |
|--------|-----------------------------|--------|--------------------------------------|
| POST   | `/api/v1/users/register`    | 201    | Register a new user account          |

#### Request — `POST /api/v1/users/register`

```json
{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@example.com",
  "password": "SecurePass123!"
}
```

#### Response — `201 Created`

```json
{
  "id": 1,
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@example.com",
  "createdAt": "2024-01-15T09:45:00"
}
```

#### Error Responses

| Status | Condition                              |
|--------|----------------------------------------|
| 400    | Missing or invalid request fields      |
| 409    | Email address already registered       |
