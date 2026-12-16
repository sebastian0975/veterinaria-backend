// ============ QUÉ ES ============
// Repositorio: lee y guarda usuarios.
// ============ SE COMUNICA CON ============
// Recibe de: AuthService, DataLoader, OrdenService, UsuarioService
// Llama a:   MySQL (tabla usuario), Usuario
// ============ DÓNDE ESTÁ ============
// findByEmail() -> busca por correo (login)
// findByRun()   -> busca por RUN (evita repetidos)

package cl.veterinaria.tienda.repository;

import cl.veterinaria.tienda.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    // [LEER - por RUN] Busca un usuario por su RUN (para no repetirlo en el registro)
    Optional<Usuario> findByRun(String run);
}
