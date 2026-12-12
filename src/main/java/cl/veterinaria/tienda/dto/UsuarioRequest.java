package cl.veterinaria.tienda.dto;

// [DTO] Datos para crear un usuario.
// Lo usa el registro (rol CLIENTE) y el administrador (elige el rol).
public record UsuarioRequest(
        String run,
        String nombre,
        String apellidos,
        String email,
        String password,
        String region,
        String comuna,
        String direccion,
        String rol
) {
}
