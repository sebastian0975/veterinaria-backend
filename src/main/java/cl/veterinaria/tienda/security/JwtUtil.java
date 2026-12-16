// ============ QUÉ ES ============
// Crea y verifica los tokens JWT.
// ============ SE COMUNICA CON ============
// Recibe de: AuthService, JwtFilter
// Llama a:   application.properties (jwt.secret y jwt.expiracion)
// ============ DÓNDE ESTÁ ============
// generarToken()  -> token con correo, rol y fecha de expiración
// obtenerClaims() -> verifica la firma y la fecha; si no sirve, lanza error

package cl.veterinaria.tienda.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secreto;

    @Value("${jwt.expiracion}")
    private long expiracion;

    private SecretKey clave() {
        return Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    // Genera el token con el correo y el rol del usuario
    public String generarToken(String email, String rol) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(email)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracion))
                .signWith(clave())
                .compact();
    }

    // Verifica la firma y la fecha de expiración; si el token no sirve lanza una excepción
    public Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(clave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
