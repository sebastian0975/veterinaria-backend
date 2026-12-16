// ============ QUÉ ES ============
// Pruebas unitarias (JUnit + Mockito) de JwtUtil.
// ============ SE COMUNICA CON ============
// Recibe de: Maven (mvn test)
// Llama a:   JwtUtil
// ============ DÓNDE ESTÁ ============
// @Test tokenGuardaCorreoYRol()
// @Test tokenVencidoSeRechaza()

package cl.veterinaria.tienda.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// [PRUEBAS - JWT] Revisa que el token guarde el correo y el rol, y que un token vencido se rechace
class JwtUtilTest {

    private static final String CLAVE = "clave-de-prueba-para-jwt-de-veterinaria-2026";

    // [PRUEBA - GENERAR] El token trae el correo (sub) y el rol
    @Test
    void tokenGuardaCorreoYRol() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secreto", CLAVE);
        ReflectionTestUtils.setField(jwtUtil, "expiracion", 3600000L);

        String token = jwtUtil.generarToken("ana@duoc.cl", "VENDEDOR");
        Claims claims = jwtUtil.obtenerClaims(token);

        assertEquals("ana@duoc.cl", claims.getSubject());
        assertEquals("VENDEDOR", claims.get("rol", String.class));
    }

    // [PRUEBA - VERIFICAR] Un token vencido se rechaza
    @Test
    void tokenVencidoSeRechaza() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secreto", CLAVE);
        ReflectionTestUtils.setField(jwtUtil, "expiracion", -1000L);

        String token = jwtUtil.generarToken("ana@duoc.cl", "CLIENTE");

        assertThrows(ExpiredJwtException.class, () -> jwtUtil.obtenerClaims(token));
    }
}
