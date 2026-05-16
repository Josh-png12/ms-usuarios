package dan.ms.tp.msusuarios.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Swagger / OpenAPI 3.
 * Acceder en: http://localhost:8080/usuarios/swagger-ui/index.html
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "MS Usuarios API",
                version = "1.0.0",
                description = "Microservicio para la gestión de usuarios y clientes del sistema DAN.",
                contact = @Contact(
                        name = "Joshua Navarro",
                        email = "joshuanavarro933@gmail.com"
                )
        ),
        servers = {
                @Server(url = "/usuarios", description = "Servidor local"),
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT obtenido desde POST /api/auth/login"
)
public class OpenApiConfig {
    // La configuración se realiza via anotaciones
}
