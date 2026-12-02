package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    // Cambia solo el nombre y el email. La clave y el rol no se tocan.
    public Usuario actualizar(Long id, Usuario datos) {
        Usuario usuario = buscar(id);
        usuario.setNombre(datos.getNombre());
        usuario.setEmail(datos.getEmail());
        try {
            return usuarioRepository.save(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
    }

    // Elimina el usuario. Si tiene órdenes, la base lo impide y se responde con 409.
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        try {
            usuarioRepository.delete(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario tiene órdenes asociadas");
        }
    }
}