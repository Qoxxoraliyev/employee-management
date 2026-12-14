package com.muhammadali.employee_management.security.config;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Employee Management API",
                version = "1.0",
                description = """
                        REST API for managing employees, departments, salaries and documents \
                        with JWT authentication and role-based access control.

                        **Demo accounts** – log in via `POST /api/users/login`, copy `accessToken`, \
                        then click **Authorize**:

                        | Role | Email | Password | Access |
                        |------|-------|----------|--------|
                        | ADMIN | `admin@demo.com` | `Admin123!` | Full access |
                        | MANAGER | `user@demo.com` | `User123!` | Read-only |
                        """,
                contact = @Contact(
                        name = "Muhammadali Qoxxoraliyev",
                        url = "https://github.com/Qoxxoraliyev"
                )
        ),
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in= SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
