# Spring Security JWT Authentication

A Spring Boot application implementing JWT-based authentication with role-based access control (RBAC) and OAuth2 Google login.

## Features

- **JWT Authentication** - Stateless authentication with 2-minute token expiration
- **User Registration & Login** - Email/password authentication with BCrypt encryption
- **OAuth2 Google Login** - Social authentication integration
- **Role-Based Access Control** - Three roles: `ROLE_USER`, `ROLE_ADMIN`, `ROLE_CUSTOMER`
- **Method-Level Security** - Using `@PreAuthorize` annotations
- **RESTful API** - Clean REST endpoints for user management

## Tech Stack

- **Java 17**
- **Spring Boot 3.x**
- **Spring Security 6**
- **JWT (JSON Web Tokens)**
- **MySQL** - Database
- **Lombok** - Reduce boilerplate code
- **Maven** - Dependency management

## Prerequisites

- Java 17 or higher
- MySQL 8.0+
- Maven 3.6+

## Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE ecommerce_security;
```

2. The application will auto-create tables on startup (using `ddl-auto: update`)

## Configuration

Update `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce_security
    username: root
    password: root

  security:
    oauth2:
      client:
        registration:
          google:
            client-id: YOUR_GOOGLE_CLIENT_ID
            client-secret: YOUR_GOOGLE_CLIENT_SECRET

jwt:
  secret: YOUR_SECRET_KEY_HERE
  expiration: 120000  # 2 minutes in milliseconds
```

## Running the Application

```bash
# Clone the repository
git clone <repository-url>
cd Spring\ Security

# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Public Endpoints

#### Register User
```http
POST /api/v1/users/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "Password123!",
  "verifyPassword": "Password123!"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "john@example.com",
  "password": "Password123!"
}
```

**Response:** `200 OK`
```json
{
  "message": "Login successful",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 120,
  "username": "john_doe",
  "email": "john@example.com"
}
```

### Protected Endpoints

All protected endpoints require the JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

#### Get User by ID
```http
GET /api/v1/users/{id}
```

**Authorization:** Admin OR owner of the resource

**Response:** `200 OK`
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

#### Get All Users
```http
GET /api/v1/users
```

**Authorization:** Admin only

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com"
  },
  {
    "id": 2,
    "username": "jane_smith",
    "email": "jane@example.com"
  }
]
```

## Authorization Rules

| Endpoint | Required Role | Additional Rules |
|----------|--------------|------------------|
| `POST /api/v1/users/register` | None (Public) | - |
| `POST /api/v1/auth/login` | None (Public) | - |
| `GET /api/v1/users/{id}` | `ROLE_ADMIN` or Owner | User can access their own data |
| `GET /api/v1/users` | `ROLE_ADMIN` | Admin only |

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);
```

### User Roles Table
```sql
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

## Making a User Admin

To grant admin privileges to a user:

```sql
INSERT INTO user_roles (user_id, role) VALUES (1, 'ROLE_ADMIN');
```

## Security Features

- **Password Encryption** - BCrypt hashing algorithm
- **Stateless Sessions** - JWT-based, no server-side sessions
- **Token Expiration** - Tokens expire after 2 minutes
- **Method Security** - `@PreAuthorize` annotations on controller methods
- **CSRF Disabled** - For stateless REST API
- **Custom Access Denied Handler** - Returns proper 403 JSON responses

## OAuth2 Google Login

Access the OAuth2 login flow:
```
http://localhost:8080/oauth2/authorization/google
```

On successful authentication, the app redirects with a JWT token.

## Error Responses

### 401 Unauthorized
```json
{
  "error": "Unauthorized",
  "message": "Invalid or expired token"
}
```

### 403 Forbidden
```json
{
  "error": "Access Denied",
  "message": "You don't have permission to access this resource"
}
```

### 400 Bad Request
```json
{
  "error": "Bad Request",
  "message": "Passwords don't match"
}
```

## Testing with cURL

### Register
```bash
curl -X POST http://localhost:8080/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test123!",
    "verifyPassword": "Test123!"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test@example.com",
    "password": "Test123!"
  }'
```

### Get User (with token)
```bash
curl -X GET http://localhost:8080/api/v1/users/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

## Project Structure

```
src/main/java/com/springsecurity/
├── config/
│   └── SecurityConfig.java          # Spring Security configuration
├── controller/
│   ├── AuthController.java          # Login endpoint
│   └── UserController.java          # User management endpoints
├── dto/
│   ├── LoginRequest.java            # Login request DTO
│   ├── UserRequestDTO.java          # User registration DTO
│   └── UserResponseDTO.java         # User response DTO
├── entity/
│   └── User.java                    # User entity (implements UserDetails)
├── enums/
│   └── Role.java                    # User roles enum
├── filter/
│   └── JwtAuthenticationFilter.java # JWT validation filter
├── handler/
│   └── OAuth2AuthenticationSuccessHandler.java
├── mapper/
│   └── UserMapper.java              # Entity-DTO mapper
├── repository/
│   └── UserRepository.java          # JPA repository
├── service/
│   └── UserService.java             # Business logic
└── util/
    └── JwtUtil.java                 # JWT generation/validation
```

## License

This project is licensed under the MIT License.

## Contributing

Pull requests are welcome. For major changes, please open an issue first to discuss what you would like to change.
