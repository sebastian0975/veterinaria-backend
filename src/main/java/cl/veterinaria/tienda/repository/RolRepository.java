// ============ QUÉ ES ============
// Repositorio: lee y guarda roles.
// ============ SE COMUNICA CON ============
// Recibe de: DataLoader, UsuarioService
// Llama a:   MySQL (tabla roles), Rol
// ============ DÓNDE ESTÁ ============
// findByNombre() -> busca un rol por su nombre

package cl.veterinaria.tienda.repository;

import cl.veterinaria.tienda.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(String nombre);
}
