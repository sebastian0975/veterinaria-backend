// ============ QUÉ ES ============
// Lógica de inicio de sesión, registro y renovación del token.
// ============ SE COMUNICA CON ============
// Recibe de: AuthController
// Llama a:   AuthResponse, JwtUtil, LoginRequest, RegistroRequest, Usuario, UsuarioRepository,
//            UsuarioRequest, UsuarioService, Validaciones
// ============ DÓNDE ESTÁ ============
// registrar() -> crea la cuenta siempre como CLIENTE
// login()     -> compara la contraseña con BCrypt y entrega el token
// renovar()   -> entrega un token nuevo
// crearRespuesta() -> arma token, nombre, correo y rol

package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.dto.AuthResponse;
import cl.veterinaria.tienda.dto.LoginRequest;
import cl.veterinaria.tienda.dto.RegistroRequest;
import cl.veterinaria.tienda.dto.UsuarioRequest;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import cl.veterinaria.tienda.security.JwtUtil;
import cl.veterinaria.tienda.util.Validaciones;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// [SERVICIO] Inicio de sesión, registro y renovación del token.
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UsuarioRepository usuarioRepository,
                       UsuarioService usuarioService,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // [CREAR - registro] Un visitante se registra. La cuenta siempre queda con el rol CLIENTE.
    public AuthResponse registrar(RegistroRequest datos) {
        UsuarioRequest pedido = new UsuarioRequest(
                datos.run(), datos.nombre(), datos.apellidos(), datos.email(), datos.password(),
                datos.region(), datos.comuna(), datos.direccion(), "CLIENTE", datos.fechaNacimiento());

        Usuario usuario = usuarioService.crear(pedido);
        return crearRespuesta(usuario);
    }

    // [SESIÓN - iniciar] Revisa el correo y la contraseña. Si son correctos, entrega un token JWT.
    public AuthResponse login(LoginRequest datos) {
        Validaciones.obligatorio(datos.email(), "El correo");
        Validaciones.obligatorio(datos.password(), "La contraseña");

        Usuario usuario = usuarioRepository.findByEmail(datos.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        // matches compara la contraseña escrita con la versión cifrada guardada
        if (!passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        return crearRespuesta(usuario);
    }

    // [SESIÓN - renovar] Con un token válido, entrega un token nuevo.
    // El correo viene del token ya revisado por JwtFilter.
    public AuthResponse renovar(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        return crearRespuesta(usuario);
    }

    // [SESIÓN] Arma la respuesta: token, nombre, correo y rol
    private AuthResponse crearRespuesta(Usuario usuario) {
        String rol = usuario.getRol().getNombre();
        String token = jwtUtil.generarToken(usuario.getEmail(), rol);
        return new AuthResponse(token, usuario.getNombre(), usuario.getEmail(), rol);
    }
}
