// ============ QUÉ ES ============
// DTO: datos que llegan al iniciar sesión.
// ============ SE COMUNICA CON ============
// Recibe de: AuthController, AuthService
// Llama a:   nadie (solo guarda datos)
// ============ DÓNDE ESTÁ ============
// email y password

package cl.veterinaria.tienda.dto;

public record LoginRequest(String email, String password) {
}
