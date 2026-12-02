package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.dto.AuthResponse;
import cl.veterinaria.tienda.dto.LoginRequest;
import cl.veterinaria.tienda.dto.RegistroRequest;
import cl.veterinaria.tienda.model.Rol;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.RolRepository;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import cl.veterinaria.tienda.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UsuarioRepository usuarioRepository,
                       RolRepository rolRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Quien se registra desde la tienda siempre queda con rol CLIENTE
    public AuthResponse registrar(RegistroRequest datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()
                || datos.email() == null || datos.email().isBlank()
                || datos.password() == null || datos.password().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nombre, correo y contraseña (mínimo 6 caracteres) son obligatorios");
        }

        if (usuarioRepository.findByEmail(datos.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falta el rol CLIENTE"));

        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre());
        usuario.setEmail(datos.email());
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        usuario.setRol(rolCliente);
        usuarioRepository.save(usuario);

        return crearRespuesta(usuario);
    }

    public AuthResponse login(LoginRequest datos) {
        Usuario usuario = usuarioRepository.findByEmail(datos.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        if (!passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        return crearRespuesta(usuario);
    }

    // Renovación: entrega un token nuevo a quien ya tiene un token válido
    public AuthResponse renovar(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        return crearRespuesta(usuario);
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        String rol = usuario.getRol().getNombre();
        String token = jwtUtil.generarToken(usuario.getEmail(), rol);
        return new AuthResponse(token, usuario.getNombre(), usuario.getEmail(), rol);
    }
}
