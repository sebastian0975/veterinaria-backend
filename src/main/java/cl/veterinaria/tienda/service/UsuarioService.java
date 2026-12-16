// ============ QUÉ ES ============
// Lógica de negocio de los usuarios.
// ============ SE COMUNICA CON ============
// Recibe de: AuthService, UsuarioController
// Llama a:   MySQL (a través de los repositorios), Rol, RolRepository, Usuario, UsuarioRepository,
//            UsuarioRequest, Validaciones
// ============ DÓNDE ESTÁ ============
// listar() / buscar()  -> leer
// crear()   -> valida, cifra la contraseña y guarda
// actualizar() -> cambia los datos personales
// eliminar() -> borra el usuario
// validarCreacion() / validarEdicion() -> reglas

package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.dto.UsuarioRequest;
import cl.veterinaria.tienda.model.Rol;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.RolRepository;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import cl.veterinaria.tienda.util.Validaciones;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

// [SERVICIO] Lógica de negocio de los usuarios.
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // [LEER - lista] Devuelve todos los usuarios (la contraseña no viaja gracias a @JsonIgnore)
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    // [LEER - uno] Busca un usuario por id. Si no existe, responde 404.
    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    // [CREAR] Crea un usuario nuevo con todos sus datos. La contraseña se guarda cifrada.
    public Usuario crear(UsuarioRequest datos) {
        validarCreacion(datos);
        String run = datos.run().toUpperCase(); // el dígito K siempre se guarda en mayúscula

        if (usuarioRepository.findByEmail(datos.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }
        if (usuarioRepository.findByRun(run).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese RUN");
        }

        Rol rol = rolRepository.findByNombre(datos.rol())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo de usuario no existe"));

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(datos.nombre());
        usuario.setApellidos(datos.apellidos());
        usuario.setEmail(datos.email());
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        usuario.setRegion(datos.region());
        usuario.setComuna(datos.comuna());
        usuario.setDireccion(datos.direccion());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        usuario.setRol(rol);

        return usuarioRepository.save(usuario);
    }

    // [ACTUALIZAR] Cambia los datos personales. El RUN, la contraseña y el rol no se tocan desde aquí.
    public Usuario actualizar(Long id, Usuario datos) {
        validarEdicion(datos);
        Usuario usuario = buscar(id);

        usuario.setNombre(datos.getNombre());
        usuario.setApellidos(datos.getApellidos());
        usuario.setEmail(datos.getEmail());
        usuario.setRegion(datos.getRegion());
        usuario.setComuna(datos.getComuna());
        usuario.setDireccion(datos.getDireccion());
        usuario.setFechaNacimiento(datos.getFechaNacimiento());

        try {
            return usuarioRepository.save(usuario);
        } catch (DataIntegrityViolationException e) {
            // El correo es único: si ya existe en otro usuario, respondemos 409
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
    }

    // [ELIMINAR] Borra el usuario. Si tiene órdenes, la base de datos lo impide y respondemos 409.
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        try {
            usuarioRepository.delete(usuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario tiene órdenes asociadas");
        }
    }

    // [VALIDAR - crear] Reglas de todos los datos al crear un usuario
    private void validarCreacion(UsuarioRequest datos) {
        validarFechaNacimiento(datos.fechaNacimiento());
        Validaciones.runValido(datos.run());
        validarDatosPersonales(datos.nombre(), datos.apellidos(), datos.email(),
                datos.region(), datos.comuna(), datos.direccion());
        Validaciones.rangoLargo(datos.password(), 4, 10, "La contraseña");
        Validaciones.obligatorio(datos.rol(), "El tipo de usuario");
    }

    // [VALIDAR - editar] Reglas de los datos personales al editar
    private void validarEdicion(Usuario datos) {
        validarFechaNacimiento(datos.getFechaNacimiento());
        validarDatosPersonales(datos.getNombre(), datos.getApellidos(), datos.getEmail(),
                datos.getRegion(), datos.getComuna(), datos.getDireccion());
    }

    // [VALIDAR] Reglas que comparten el alta y la edición
    // [VALIDAR] La fecha de nacimiento es opcional, pero si viene no puede ser futura
    private void validarFechaNacimiento(LocalDate fecha) {
        if (fecha != null && fecha.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de nacimiento no puede ser futura");
        }
    }

    private void validarDatosPersonales(String nombre, String apellidos, String email,
                                        String region, String comuna, String direccion) {
        Validaciones.obligatorio(nombre, "El nombre");
        Validaciones.maximo(nombre, 50, "El nombre");
        Validaciones.obligatorio(apellidos, "Los apellidos");
        Validaciones.maximo(apellidos, 100, "Los apellidos");
        Validaciones.correoPermitido(email);
        Validaciones.maximo(email, 100, "El correo");
        Validaciones.obligatorio(region, "La región");
        Validaciones.obligatorio(comuna, "La comuna");
        Validaciones.obligatorio(direccion, "La dirección");
        Validaciones.maximo(direccion, 300, "La dirección");
    }
}
