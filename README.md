# Public Fleet Transport Management System (PTFMS)

## Phase 1: Project Setup and Core Infrastructure

This phase includes the basic project structure, database configuration, initial schema migration, and entity models setup.

### Features Implemented

- Basic project structure setup
- Database configuration with MySQL
- Flyway migration setup with initial schema
- Entity model creation (User, Vehicle, Route, BreakLog, AuditLog, RefreshToken)
- Repository interfaces
- Basic security configuration (to be expanded later)
- Exception handling framework
- OpenAPI/Swagger configuration

### Running the Application

1. Ensure MySQL is running with a database named 'ptfms'
2. Update the database connection details in `application.properties` if needed
3. Run the application using Maven:

```bash
mvn spring-boot:run
```

4. Access the API at: http://localhost:8080/api/v1
5. Access the Swagger UI at: http://localhost:8080/api/v1/custom-swagger-ui
   (Alternative: http://localhost:8080/api/v1/swagger-ui/index.html)
6. Check the API health at: http://localhost:8080/api/v1/health
7. View API documentation directly: http://localhost:8080/api/v1/custom-api-docs

### Next Steps (Phase 2)

In the next phase, we'll implement:

- Complete JWT authentication
- Role-based access control (RBAC)
- User management functionality
- Password security and validation

## Database Schema

The initial database schema includes the following tables:

- `users`: Store user information with roles (USER, DRIVER, MANAGER)
- `vehicles`: Store vehicle details with status and assignments
- `routes`: Store route information with service hours
- `break_logs`: Store driver break logs with status tracking
- `refresh_tokens`: Store refresh tokens for authentication
- `audit_logs`: Store audit trail of system actions

## Security

Currently, the application has basic security with HTTP Basic Authentication.
In Phase 2, this will be replaced with a JWT-based authentication system with proper RBAC.
