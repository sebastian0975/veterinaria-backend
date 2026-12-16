// ============ QUÉ ES ============
// Configuración de Swagger: documenta la API y permite pegar el token JWT.
// ============ SE COMUNICA CON ============
// Recibe de: Swagger (/swagger-ui/index.html)
// Llama a:   nadie (solo guarda datos)
// ============ DÓNDE ESTÁ ============
// @OpenAPIDefinition / @SecurityScheme -> título y botón Authorize

package cl.veterinaria.tienda.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Configuración de Swagger: permite pegar el token JWT con el botón "Authorize"
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "API Veterinaria San Marcos", version = "1.0"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
