// ============ QUÉ ES ============
// Rutas de /api/v1/auth: login, registro y renovación del token.
// ============ SE COMUNICA CON ============
// Recibe de: frontend (services/api.js)
// Llama a:   AuthResponse, AuthService, LoginRequest, RegistroRequest
// ============ DÓNDE ESTÁ ============
// login()    -> POST /login (pública)
// registro() -> POST /registro (pública)
// renovar()  -> POST /renovar (necesita token)

package cl.veterinaria.tienda.controller;

import cl.veterinaria.tienda.dto.AuthResponse;
import cl.veterinaria.tienda.dto.LoginRequest;
import cl.veterinaria.tienda.dto.RegistroRequest;
import cl.veterinaria.tienda.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// [CONTROLADOR] Rutas de sesión: login, registro y renovación del token.
@Tag(name = "auth", description = "Inicio de sesión, registro y renovación del token JWT")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // [SESIÓN - iniciar] Ruta pública
    @Operation(summary = "Iniciar sesión", description = "Revisa correo y contraseña. Devuelve un token JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión iniciada con token"),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    // [CREAR - registro] Ruta pública. La cuenta queda como CLIENTE.
    @Operation(summary = "Registrarse", description = "Crea una cuenta de cliente con todos sus datos.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cuenta creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "Correo o RUN ya existen")
    })
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registro(@RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    // [SESIÓN - renovar] Necesita token válido
    @Operation(summary = "Renovar token", description = "Con un token válido entrega uno nuevo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token renovado"),
            @ApiResponse(responseCode = "401", description = "Token inválido o vencido")
    })
    @PostMapping("/renovar")
    public AuthResponse renovar(Authentication autenticacion) {
        return authService.renovar(autenticacion.getName());
    }
}
