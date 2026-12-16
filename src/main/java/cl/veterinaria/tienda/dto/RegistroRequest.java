package cl.veterinaria.tienda.dto;

import java.time.LocalDate;

// [DTO] Datos que llegan desde el formulario de registro. fechaNacimiento es opcional.
public record RegistroRequest(
        String run,
        String nombre,
        String apellidos,
        String email,
        String password,
        String region,
        String comuna,
        String direccion,
        LocalDate fechaNacimiento
) {
}
