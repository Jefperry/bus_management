# Public Fleet Transport Management System (PTFMS)

## Phase 1: Core Infrastructure & Authentication - COMPLETED ✅

This phase includes the complete authentication system, database setup, role-based access control, and containerization.

### Features Implemented

#### 🔐 **JWT Authentication System**

- Email/password login with JWT access tokens (15 min expiry)
- Refresh token mechanism (7 days expiry) with database storage
- Secure token generation using HMAC SHA-256
- Token revocation on logout
- Password encryption using BCrypt

#### 👥 **Role-Based Access Control (RBAC)**

- Three user roles: USER (Passenger), DRIVER, MANAGER
- Method-level security with `@PreAuthorize` annotations
- JWT-based stateless authentication
- Role-specific API endpoints

#### 🗄️ **Database & Infrastructure**

- MySQL 8.x database with complete schema
- Flyway migrations for version control
- JPA entities with proper relationships
- Repository interfaces with custom queries

#### 📊 **Monitoring & Observability**

- Spring Boot Actuator endpoints (`/actuator/health`, `/actuator/metrics`)
- Health checks for application and database
- Comprehensive logging configuration
- Request/response correlation IDs

#### 🐳 **Containerization**

- Multi-stage Dockerfile with optimized production image
- Docker Compose setup with MySQL and application
- Development environment with database management tools
- Health checks and resource limits

#### 📚 **API Documentation**

- Complete OpenAPI 3.0 specification
- Swagger UI with JWT authentication support
- Interactive API testing with Bearer token support
- Comprehensive endpoint documentation

### Running the Application

#### Prerequisites

- Java 17+
- Maven 3.6+
- Docker & Docker Compose (recommended)
- MySQL 8.x (if running locally)

#### Option 1: Docker Compose (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd bus_management

# Start the complete application stack
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop the application
docker-compose down
```

#### Option 2: Local Development

1. **Start MySQL Database**

   ```bash
   # Using Docker
   docker run -d --name ptfms-mysql \
     -e MYSQL_DATABASE=ptfms \
     -e MYSQL_ROOT_PASSWORD=rootpassword \
     -p 3306:3306 \
     mysql:8.0
   ```

2. **Update Database Configuration**

   ```bash
   # Edit src/main/resources/application.properties
   spring.datasource.url=jdbc:mysql://localhost:3306/ptfms
   spring.datasource.username=root
   spring.datasource.password=rootpassword
   ```

3. **Run the Application**

   ```bash
   # Using Maven
   ./mvnw spring-boot:run

   # Or using Java
   ./mvnw clean package
   java -jar target/bus_management-0.0.1-SNAPSHOT.jar
   ```

### API Endpoints

#### 🔑 Authentication Endpoints

- `POST /api/v1/auth/login` - User login (email/password)
- `POST /api/v1/auth/refresh` - Refresh access token
- `POST /api/v1/auth/logout` - Logout and revoke tokens
- `GET /api/v1/auth/health` - Auth service health check

#### 👤 User Endpoints

- `GET /api/v1/users/me` - Current user profile (authenticated)
- `GET /api/v1/users` - All users (MANAGER only)
- `GET /api/v1/users/driver-info` - Driver info (DRIVER only)
- `GET /api/v1/users/dashboard` - User dashboard (authenticated)

#### 📊 Monitoring Endpoints

- `GET /api/v1/actuator/health` - Application health
- `GET /api/v1/actuator/metrics` - Application metrics
- `GET /api/v1/actuator/info` - Application info

#### 📚 Documentation Endpoints

- `GET /api/v1/swagger-ui/index.html` - Swagger UI
- `GET /api/v1/api-docs` - OpenAPI specification
- `GET /api/v1/custom-swagger-ui` - Custom Swagger UI

### Testing the Authentication

#### 1. Create a Test User (Manual Database Insert)

```sql
INSERT INTO users (email, password_hash, role, full_name, is_active)
VALUES (
  'admin@ptfms.com',
  '$2a$10$YourBCryptHashedPasswordHere',
  'MANAGER',
  'System Administrator',
  true
);
```

#### 2. Login via API

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@ptfms.com",
    "password": "your-password"
  }'
```

#### 3. Use Access Token

```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### 4. Refresh Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN"
  }'
```

### Environment Variables

#### Production Configuration

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:3306/ptfms
SPRING_DATASOURCE_USERNAME=your-username
SPRING_DATASOURCE_PASSWORD=your-password

# JWT Security (IMPORTANT: Change in production!)
APP_JWT_SECRET=your-256-bit-secret-key-change-this-in-production
APP_JWT_ACCESS_TOKEN_EXPIRATION=900000
APP_JWT_REFRESH_TOKEN_EXPIRATION=604800000

# Actuator Security
MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE=health,metrics
```

### Database Schema

The application uses the following main tables:

- `users` - User accounts with roles (USER, DRIVER, MANAGER)
- `vehicles` - Fleet vehicles with status and assignments
- `routes` - Transport routes with service hours
- `break_logs` - Driver break records with status tracking
- `refresh_tokens` - JWT refresh tokens for authentication
- `audit_logs` - System audit trail for actions

### Security Features

#### 🔒 **Authentication Security**

- BCrypt password hashing with salt
- JWT tokens signed with HMAC SHA-256
- Refresh token storage and revocation
- Stateless authentication (no server sessions)

#### 🛡️ **Authorization Security**

- Role-based access control (RBAC)
- Method-level security annotations
- JWT token validation on each request
- Automatic token expiration

#### 🌐 **Web Security**

- CORS configuration for cross-origin requests
- CSRF protection disabled for stateless API
- Security headers for production deployment
- Input validation and sanitization

### Next Steps (Phase 2)

The next phase will implement:

- **Vehicle Management**: Complete CRUD operations for vehicles
- **Route Management**: Transport route definitions and assignments
- **Driver Assignment**: Vehicle-driver relationships
- **Audit Logging**: Comprehensive action tracking
- **Validation Rules**: Business rule enforcement
- **Manager Dashboard**: Administrative interfaces

### Troubleshooting

#### Common Issues

1. **Database Connection Failed**

   ```bash
   # Check if MySQL is running
   docker ps | grep mysql

   # Check database logs
   docker logs ptfms-mysql
   ```

2. **JWT Token Invalid**

   - Check token expiration (15 minutes for access tokens)
   - Verify Bearer token format: `Bearer <token>`
   - Ensure token is not revoked

3. **Access Denied (403)**

   - Verify user has correct role for endpoint
   - Check JWT token contains proper authorities
   - Confirm user account is active

4. **Application Won't Start**

   ```bash
   # Check application logs
   docker logs ptfms-app

   # Verify database is healthy
   docker exec ptfms-mysql mysqladmin ping
   ```

### Development Tools

- **Database Management**: Adminer available at http://localhost:8081 (dev profile)
- **API Testing**: Swagger UI at http://localhost:8080/api/v1/swagger-ui/index.html
- **Health Monitoring**: Actuator at http://localhost:8080/api/v1/actuator/health
- **Logs**: `docker-compose logs -f app`

---

## 🚀 **Development Phases Overview**

This project follows a structured, incremental development approach with 8 distinct phases. Each phase builds upon the previous ones, ensuring a solid foundation and systematic feature delivery.

### Phase 1: Core Infrastructure & Authentication ✅ **COMPLETED**

**Goal**: Establish the foundation and basic authentication.

- [x] Project skeleton (package structure, configs, README)
- [x] Database setup (Flyway migration: V1\_\_init.sql)
- [x] Entity models: User, Vehicle, Route, BreakLog, AuditLog, RefreshToken
- [x] Repository interfaces
- [x] Basic authentication: email/password, JWT access & refresh tokens
- [x] Basic RBAC: USER, DRIVER, MANAGER roles
- [x] Health check endpoint (/actuator/health)
- [x] OpenAPI/Swagger documentation (/swagger-ui)
- [x] Dockerfile + docker-compose for app + MySQL

### Phase 2: Vehicle & Route Management (Manager) ✅ **COMPLETED**

**Goal**: CRUD for vehicles and routes, with assignments.

- [x] Vehicle CRUD endpoints (Manager only)
- [x] Route CRUD endpoints (Manager only)
- [x] Basic validation rules (plate number, capacity, route code, service hours)
- [x] Vehicle-route relationship model setup
- [x] Driver assignment business logic
- [x] Vehicle-route assignment endpoints (assign/unassign)
- [x] Driver assignment controller endpoints (assign/unassign)
- [x] Audit logging for create/update/delete actions
- [x] Comprehensive audit trail with JSON metadata
- [x] Security context integration for audit logs

### Phase 3: Driver Management & Break Logs ✅ **COMPLETED**

**Goal**: Driver CRUD and break log workflow.

- [x] CRUD for drivers (Manager)
- [x] Assign vehicles to drivers
- [x] Driver endpoints: start/end break logs (with reason, location, validation)
- [x] Manager endpoints: view/filter/flag break logs
- [x] Enforce break log business rules (max duration, status transitions)
- [x] Audit logging for break log actions

### Phase 4: Passenger Portal & Read-Only APIs 👥 **COMPLETED** ✅

**Goal**: Read-only endpoints for passengers.

- [x] List active vehicles and assigned routes
- [x] Search/filter vehicles (by route, capacity, status)
- [x] Read-only endpoints for routes and vehicles
- [x] Public API controller with role-based security
- [x] Pagination support for all public endpoints
- [x] Search functionality for vehicles and routes
- [x] Vehicle-route relationship queries

### Phase 5: Audit, Monitoring, & Observability 📊 **PLANNED**

**Goal**: System monitoring and audit trails.

- [ ] Audit log endpoints (Manager)
- [ ] Request/response logging for write endpoints
- [ ] Spring Boot Actuator: /actuator/health, /actuator/metrics, /actuator/info
- [ ] Log correlation IDs (MDC) for tracing

### Phase 6: Security Hardening & Compliance 🔒 **PLANNED**

**Goal**: Strengthen security and compliance.

- [ ] Password policy enforcement (length, blacklist, lockout)
- [ ] CORS configuration
- [ ] Rate limiting for auth/public endpoints
- [ ] JWT signing with rotating keys
- [ ] Input validation & size limits
- [ ] Audit privileged actions

### Phase 7: Testing & DevOps 🧪 **PLANNED**

**Goal**: Ensure reliability and maintainability.

- [ ] Unit and integration tests (80%+ coverage)
- [ ] Testcontainers for DB tests
- [ ] CI setup (GitHub Actions)
- [ ] Seed data for dev environment
- [ ] Postman collection or .http scripts for key flows

### Phase 8+: Stretch Goals 🌟 **FUTURE**

**Advanced features for enhanced functionality.**

- [ ] Realtime vehicle status (WebSocket/SSE)
- [ ] CSV import/export
- [ ] Full-text search
- [ ] Soft deletes/recovery
- [ ] Notifications (email)
- [ ] 2FA for managers
- [ ] API keys for partners

---

## 🎯 **Phase 4 - Passenger Portal & Read-Only APIs - COMPLETED ✅**

### Implementation Summary

Phase 4 successfully implemented comprehensive passenger-facing APIs:

#### 🚐 **Public Vehicle API**

- `GET /api/v1/public/vehicles` - List all active vehicles with pagination
- `GET /api/v1/public/vehicles/{id}` - Get specific vehicle details
- `GET /api/v1/public/vehicles/search` - Advanced vehicle search and filtering
- `GET /api/v1/public/routes/{routeId}/vehicles` - Get vehicles by route

#### 🛣️ **Public Route API**

- `GET /api/v1/public/routes` - List all routes with optional vehicle information
- `GET /api/v1/public/routes/{id}` - Get specific route details
- `GET /api/v1/public/routes/search` - Advanced route search and filtering

#### 🔧 **Key Features Delivered**

- **Role-Based Security**: USER, DRIVER, and MANAGER roles can access public APIs
- **Filtered Data**: Only ACTIVE vehicles visible to passengers
- **Pagination Support**: All endpoints support pagination with configurable page sizes
- **Search & Filtering**: Advanced search capabilities for vehicles and routes
- **Clean DTOs**: Dedicated public response DTOs without sensitive information
- **OpenAPI Documentation**: Complete Swagger documentation for all endpoints

**Files Created:**

- `PublicController.java` - Main REST controller for public APIs
- `PublicVehicleService.java` - Business logic for public vehicle operations
- `PublicRouteService.java` - Business logic for public route operations
- `PublicVehicleResponse.java` - DTO for public vehicle information
- `PublicRouteResponse.java` - DTO for public route information
- `PublicVehicleSearchRequest.java` - DTO for vehicle search criteria
- `PublicRouteSearchRequest.java` - DTO for route search criteria

**Next Phase**: Phase 5 - Audit, Monitoring, & Observability 📊

---
