package cl.veterinaria.tienda.dto;

import java.time.LocalDate;

// [DTO] Datos para crear un usuario. Lo usa el registro (rol CLIENTE) y el administrador (elige el rol).
// fechaNacimiento es opcional.
public record UsuarioRequest(
        String run,
        String nombre,
        String apellidos,
        String email,
        String password,
        String region,
        String comuna,
        String direccion,
        String rol,
        LocalDate fechaNacimiento
) {
}
