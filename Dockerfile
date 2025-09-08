# Multi-stage Docker build for Spring Boot application
# This Dockerfile creates an optimized production image for the PTFMS application

# Stage 1: Build stage
# Use Maven image with OpenJDK 17 for building the application
FROM maven:3.9.4-eclipse-temurin-17 AS build

# Set the working directory in the container
WORKDIR /app

# Copy Maven configuration files first (better Docker layer caching)
# These files change less frequently than source code
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY mvnw.cmd .

# Download dependencies (this layer will be cached if pom.xml doesn't change)
# Skip tests for faster builds, tests should run in CI/CD pipeline
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src src

# Build the application
# - Skip tests for faster Docker builds (run tests in CI/CD)
# - Clean previous builds
# - Package as JAR file
RUN ./mvnw clean package -DskipTests

# Stage 2: Runtime stage
# Use smaller JRE image for running the application
FROM eclipse-temurin:17-jre-alpine

# Install additional packages for production monitoring and debugging
RUN apk add --no-cache \
    curl \
    tzdata

# Set timezone (adjust as needed for your deployment region)
ENV TZ=UTC

# Create a non-root user for security
# Running as root is a security risk in production
RUN addgroup -g 1001 -S ptfms && \
    adduser -u 1001 -S ptfms -G ptfms

# Set the working directory
WORKDIR /app

# Copy the JAR file from build stage
# Use a consistent name for the JAR file
COPY --from=build /app/target/*.jar app.jar

# Change ownership of the app directory to ptfms user
RUN chown -R ptfms:ptfms /app

# Switch to non-root user
USER ptfms

# Expose the application port
EXPOSE 8080

# Expose actuator port (same as app port in this configuration)
EXPOSE 8080

# Set JVM options for production
# - Enable JVM optimizations for containers
# - Set memory limits (adjust based on available resources)
# - Enable garbage collection logging for monitoring
# - Set timezone
ENV JAVA_OPTS="-XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -XX:+UseG1GC \
    -XX:+UseStringDeduplication \
    -Djava.security.egd=file:/dev/./urandom \
    -Duser.timezone=UTC"

# Health check to ensure application is running properly
# This allows Docker/Kubernetes to detect if the container is healthy
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/v1/actuator/health || exit 1

# Default command to run the application
# Use exec form for proper signal handling
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# Labels for container metadata (good practice for production)
LABEL maintainer="Jef Perry <jef.perry@example.com>"
LABEL description="Public Fleet Transport Management System (PTFMS)"
LABEL version="1.0"
LABEL org.opencontainers.image.source="https://github.com/your-org/ptfms"
