# Multi-stage build for Service Discovery (Eureka Server)
FROM eclipse-temurin:21-jdk-alpine AS builder

# Set working directory
WORKDIR /app

# Copy Maven wrapper files
COPY mvnw ./
COPY .mvn .mvn/

# Copy pom.xml
COPY pom.xml ./

# Download dependencies (this layer will be cached if pom.xml doesn't change)
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw package -DskipTests -B

# Production stage
FROM eclipse-temurin:21-jre-alpine

# Add a non-root user for security
RUN adduser -D -s /bin/sh ecommerce

# Set working directory
WORKDIR /app

# Copy the JAR file from builder stage
COPY --from=builder /app/target/*.jar service-discovery.jar

# Change ownership to non-root user
RUN chown ecommerce:ecommerce service-discovery.jar

# Switch to non-root user
USER ecommerce

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8761/actuator/health || exit 1

# Expose port
EXPOSE 8761

# Run the application
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "service-discovery.jar"]