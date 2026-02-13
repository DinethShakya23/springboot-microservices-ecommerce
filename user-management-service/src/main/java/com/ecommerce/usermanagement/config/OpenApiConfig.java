package com.ecommerce.usermanagement.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info =
                @Info(
                        title = "User Management Service API",
                        version = "1.0",
                        description = "API for user authentication, authorization, and profile management",
                        contact =
                                @Contact(
                                        name = "Hansagiri Grocery Shop",
                                        email = "support@hansagiri.lk")),
        servers = {
            @Server(url = "http://localhost:8082", description = "Local Development Server"),
            @Server(url = "http://localhost:8090/api", description = "API Gateway")
        })
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {}
