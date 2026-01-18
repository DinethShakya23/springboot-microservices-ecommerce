package com.ecommerce.catalogservice;

// Spring Boot annotation used ONLY for test configurations
// This configuration will NOT be loaded in production
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

// Test-specific configuration class
// proxyBeanMethods = false improves performance by disabling method proxying
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {

        // Create and return a PostgreSQL container instance
        // Uses PostgreSQL version 16 on Alpine Linux (lightweight & fast)
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine"));
    }
}
