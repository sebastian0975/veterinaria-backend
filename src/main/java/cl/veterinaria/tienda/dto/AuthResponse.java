// ============ QUÉ ES ============
// DTO: respuesta del login y registro.
// ============ SE COMUNICA CON ============
// Recibe de: AuthController, AuthService
// Llama a:   nadie (solo guarda datos)
// ============ DÓNDE ESTÁ ============
// token, nombre, email y rol

package cl.veterinaria.tienda.dto;

public record AuthResponse(String token, String nombre, String email, String rol) {
}
