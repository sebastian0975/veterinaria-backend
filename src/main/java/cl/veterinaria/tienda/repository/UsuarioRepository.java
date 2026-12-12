package cl.veterinaria.tienda.repository;

import cl.veterinaria.tienda.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    // [LEER - por RUN] Busca un usuario por su RUN (para no repetirlo en el registro)
    Optional<Usuario> findByRun(String run);
}
