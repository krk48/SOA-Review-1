# ResolveNow

ResolveNow is an issue escalation and service-desk application built from Spring Boot microservices, an Eureka service registry, a JWT-protected API Gateway, and a React/Vite frontend.

## Architecture

```text
React frontend (5173)
        |
API Gateway (8080)
        |
Eureka (8761) ---- Auth Service (8081)
              \-- Complaint Service (8082)
               \- Assignment Service (8083)
                \ Notification Service (8084)
```

The frontend calls only the gateway. Complaint creation uses the existing Feign flow:

```text
Complaint Service -> Assignment Service -> Notification Service
```

The Feign clients use Eureka service names and forward the incoming bearer token. The gateway and downstream services validate the same JWT signature and role claim.

## Ports and service names

| Component | Port | Eureka name |
| --- | ---: | --- |
| Eureka Server | 8761 | `EUREKA-SERVER` |
| API Gateway | 8080 | `API-GATEWAY` |
| Auth Service | 8081 | `AUTH-SERVICE` |
| Complaint Service | 8082 | `COMPLAINT-SERVICE` |
| Assignment Service | 8083 | `ASSIGNMENT-SERVICE` |
| Notification Service | 8084 | `NOTIFICATION-SERVICE` |
| Frontend | 5173 | - |

Eureka dashboard: <http://localhost:8761>  
Gateway base URL: <http://localhost:8080>  
Frontend: <http://localhost:5173>

## Configuration

Set these environment variables before starting backend services:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/resolvenow_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-local-mysql-password>"
$env:RESOLVENOW_JWT_SECRET = "<a-long-local-secret-at-least-32-bytes>"
$env:RESOLVENOW_JWT_EXPIRATION_MS = "86400000"
```

`EUREKA_URL` can override the default `http://localhost:8761/eureka/`. `SERVER_PORT` can override a service port when running a second instance, for example an additional assignment instance on port 8085. Do not commit local environment files or secrets.

MySQL must be running and the `resolvenow_db` database user must have permission to create/update the existing tables. Hibernate uses `ddl-auto=update`; the application does not reset existing data.

## Startup order

From the repository root, start each backend in its own terminal:

1. MySQL
2. Eureka Server
3. Auth Service
4. Complaint Service
5. Assignment Service
6. Notification Service
7. API Gateway
8. Frontend

For each backend service:

```powershell
.\mvnw.cmd -f eureka-server\pom.xml spring-boot:run
.\mvnw.cmd -f auth-service\pom.xml spring-boot:run
.\mvnw.cmd -f complaint-service\pom.xml spring-boot:run
.\mvnw.cmd -f assignment-service\pom.xml spring-boot:run
.\mvnw.cmd -f notification-service\pom.xml spring-boot:run
.\mvnw.cmd -f api-gateway\pom.xml spring-boot:run
```

Run the frontend:

```powershell
cd frontend
npm install
npm run dev
```

The frontend is configured for `http://localhost:8080` and Vite serves it at `http://localhost:5173`.

## Authentication and authorization

Login and registration are public:

- `POST /api/auth/login`
- `POST /api/auth/register`

The login response contains a JWT and user profile (`id`, `name`, `email`, and `role`). The frontend stores these for this local demonstration and sends `Authorization: Bearer <token>` to protected gateway routes. A missing, malformed, expired, or incorrectly signed token returns `401`. A valid token without the required role returns `403`.

Roles:

- `CUSTOMER`: create and view their own complaints and notifications.
- `STAFF`: review permitted complaints, manage assignments, and view relevant notifications.
- `ADMIN`: full administrative access permitted by the backend.

The gateway enforces route/method rules and complaint, assignment, and notification services validate the token again.

## Important APIs

All paths below are accessed through the gateway:

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/register` | Register a customer/staff account |
| POST | `/api/complaints` | Create a complaint |
| GET | `/api/complaints/user/{userId}` | Get a customer's complaints |
| GET | `/api/complaints` | Get permitted complaint list |
| PUT | `/api/complaints/{id}/status` | Update complaint status |
| GET | `/api/assignments` | Get permitted assignments |
| PUT | `/api/assignments/{id}` | Update assignment status/details |
| GET | `/api/notifications/user/{userId}` | Get a user's notifications |
| GET | `/api/notifications/unread/count/{userId}` | Get unread count |
| PUT | `/api/notifications/{id}/read` | Mark a notification read |

## Existing demonstration accounts

The existing auth initializer creates these accounts when they are absent:

| Role | Email | Password |
| --- | --- | --- |
| ADMIN | `admin@resolvenow.com` | `Admin@123` |
| STAFF | `staff@resolvenow.com` | `Staff@123` |
| CUSTOMER | `customer@resolvenow.com` | `Customer@123` |

Change these credentials in a real deployment; they are included only because they are already part of the local demonstration initializer.

## Validation

Backend build and tests:

```powershell
.\mvnw.cmd clean test
```

Frontend build:

```powershell
cd frontend
npm install
npm run build
```

Manual acceptance flow:

1. Start MySQL, Eureka, all services, gateway, and frontend in the order above.
2. Open <http://localhost:5173> and log in as the customer.
3. Create a complaint and confirm it appears in the complaints list.
4. Confirm an assignment and notification are created through the Feign chain.
5. Open Notifications and mark the notification as read.
6. Log in as staff and verify permitted assignment/complaint access and assignment updates.
7. Log in as admin and verify administrative access.
8. Check an unauthenticated request returns `401`, an invalid token returns `401`, and a valid insufficient-role request returns `403`.

Docker is intentionally optional; local execution is the supported path for this project.
