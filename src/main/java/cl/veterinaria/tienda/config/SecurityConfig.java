// ============ QUÉ ES ============
// Seguridad: quién puede entrar a cada ruta, cifrado de contraseñas y CORS.
// ============ SE COMUNICA CON ============
// Recibe de: Spring Security (cada petición HTTP)
// Llama a:   JwtFilter
// ============ DÓNDE ESTÁ ============
// passwordEncoder()  -> BCrypt cifra las contraseñas
// filterChain()      -> reglas por ruta y por rol (ADMIN, VENDEDOR, CLIENTE)
// corsConfigurationSource() -> CORS: solo http://localhost:5173 puede llamar a la API

package cl.veterinaria.tienda.config;

import cl.veterinaria.tienda.security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// [SEGURIDAD] Reglas de acceso de la API: quién puede llamar a cada ruta.
// Regla general: primero se permite lo público y después todo lo demás exige token.
@Configuration
public class SecurityConfig {

    // [SEGURIDAD] Cifra las contraseñas con BCrypt (no se guardan en texto plano)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // [SEGURIDAD] Define las reglas de cada ruta
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http
                // La API no usa cookies de sesión: cada petición lleva su token
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                // STATELESS: el servidor no guarda sesiones, todo está en el token
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sin token válido responde 401 No autenticado
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        (request, response, ex) -> response.sendError(401, "No autenticado")))
                .authorizeHttpRequests(auth -> auth
                        // Públicas: Swagger, login, registro, ver productos y ver categorías
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/v1/auth/login", "/api/v1/auth/registro").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/categorias").permitAll()

                        // [ROL] Productos: solo ADMIN crea, edita y elimina
                        .requestMatchers(HttpMethod.POST, "/api/v1/productos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/productos/**").hasRole("ADMIN")

                        // [ROL] Órdenes: ver lo puede ADMIN y VENDEDOR; comprar, CLIENTE y ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/v1/ordenes/**").hasAnyRole("ADMIN", "VENDEDOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/ordenes").hasAnyRole("CLIENTE", "ADMIN")
                        // [ROL] Editar y eliminar órdenes: solo ADMIN
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ordenes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/ordenes/**").hasRole("ADMIN")

                        // [ROL] Usuarios: solo ADMIN
                        .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")

                        // Cualquier otra ruta necesita un token válido
                        .anyRequest().authenticated())
                // El filtro JWT revisa el token antes de que llegue a la regla de arriba
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // [SEGURIDAD - CORS] Solo el frontend de Vite (puerto 5173) puede llamar a la API desde el navegador
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(List.of("http://localhost:5173"));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }
}
