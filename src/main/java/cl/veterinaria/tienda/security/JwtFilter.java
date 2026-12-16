// ============ QUÉ ES ============
// Filtro que revisa el token JWT de cada petición y deja al usuario con su rol.
// ============ SE COMUNICA CON ============
// Recibe de: cada petición HTTP (lo registra SecurityConfig), SecurityConfig
// Llama a:   JwtUtil
// ============ DÓNDE ESTÁ ============
// doFilterInternal() -> lee Authorization: Bearer, valida el token y autentica

package cl.veterinaria.tienda.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// Revisa el token de cada petición y deja al usuario autenticado con su rol
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");

        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            try {
                Claims claims = jwtUtil.obtenerClaims(cabecera.substring(7));
                String rol = claims.get("rol", String.class);

                UsernamePasswordAuthenticationToken autenticacion = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            } catch (Exception e) {
                // token inválido o vencido: la petición sigue sin autenticar
            }
        }

        filterChain.doFilter(request, response);
    }
}
