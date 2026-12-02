package cl.veterinaria.tienda.controller;

import cl.veterinaria.tienda.dto.AuthResponse;
import cl.veterinaria.tienda.dto.LoginRequest;
import cl.veterinaria.tienda.dto.RegistroRequest;
import cl.veterinaria.tienda.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registro(@RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/renovar")
    public AuthResponse renovar(Authentication autenticacion) {
        return authService.renovar(autenticacion.getName());
    }
}
