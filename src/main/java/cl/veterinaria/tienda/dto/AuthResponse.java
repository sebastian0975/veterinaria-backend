package cl.veterinaria.tienda.dto;

public record AuthResponse(String token, String nombre, String email, String rol) {
}
