package cl.veterinaria.tienda.dto;

// [DTO] Datos que llegan desde el formulario de registro.
// Un DTO es solo una caja con datos: no tiene reglas ni base de datos.
public record RegistroRequest(
        String run,
        String nombre,
        String apellidos,
        String email,
        String password,
        String region,
        String comuna,
        String direccion
) {
}
