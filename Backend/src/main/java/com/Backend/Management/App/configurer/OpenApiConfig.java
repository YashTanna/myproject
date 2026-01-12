package com.Backend.Management.App.configurer;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Management App API",
                version = "v1.0",
                description = "API Documentation for the Management Application."
        )
)
// Define the Security Scheme here so it is available globally
@SecurityScheme(
        name = "Bearer Authentication", // The user will see this name in the UI dropdown
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer" // Use the standard 'bearer' scheme
)
public class OpenApiConfig {
    // This class primarily holds the annotations to configure OpenAPI
}