// ============ QUÉ ES ============
// Pruebas unitarias (JUnit + Mockito) de UsuarioService.
// ============ SE COMUNICA CON ============
// Recibe de: Maven (mvn test)
// Llama a:   UsuarioService, Rol, RolRepository, Usuario, UsuarioRepository, UsuarioRequest
// ============ DÓNDE ESTÁ ============
// @Test crearUsuarioConRolElegido()
// @Test crearConRunInvalidoLanzaErrorYNoGuarda()

package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.dto.UsuarioRequest;
import cl.veterinaria.tienda.model.Rol;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.RolRepository;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// [PRUEBAS] Pruebas unitarias del alta de usuarios.
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    // [PRUEBA - CREAR] Un usuario válido se guarda con la contraseña cifrada y el rol elegido
    @Test
    void crearUsuarioConRolElegido() {
        // PREPARAR
        Rol vendedor = new Rol();
        vendedor.setNombre("VENDEDOR");

        when(usuarioRepository.findByEmail("ana@duoc.cl")).thenReturn(Optional.empty());
        when(usuarioRepository.findByRun("123456785")).thenReturn(Optional.empty());
        when(rolRepository.findByNombre("VENDEDOR")).thenReturn(Optional.of(vendedor));
        when(passwordEncoder.encode("vend123")).thenReturn("clave-cifrada");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        UsuarioRequest pedido = new UsuarioRequest("123456785", "Ana", "Perez", "ana@duoc.cl", "vend123",
                "Región Metropolitana de Santiago", "Cerrillos", "Calle 1", "VENDEDOR", null);

        // EJECUTAR
        Usuario creado = usuarioService.crear(pedido);

        // COMPROBAR
        assertEquals("VENDEDOR", creado.getRol().getNombre());
        assertEquals("clave-cifrada", creado.getPassword());
    }

    // [PRUEBA - VALIDAR] Un RUN inválido se rechaza y no se guarda nada
    @Test
    void crearConRunInvalidoLanzaErrorYNoGuarda() {
        UsuarioRequest pedido = new UsuarioRequest("190110223", "Ana", "Perez", "ana@duoc.cl", "vend123",
                "Región Metropolitana de Santiago", "Cerrillos", "Calle 1", "VENDEDOR", null);

        assertThrows(ResponseStatusException.class, () -> usuarioService.crear(pedido));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    // [PRUEBA - VALIDAR] La fecha de nacimiento no puede ser futura
    @Test
    void fechaNacimientoFuturaLanzaError() {
        UsuarioRequest pedido = new UsuarioRequest("123456785", "Ana", "Perez", "ana@duoc.cl", "vend123",
                "Región Metropolitana de Santiago", "Cerrillos", "Calle 1", "VENDEDOR",
                LocalDate.now().plusDays(10));

        assertThrows(ResponseStatusException.class, () -> usuarioService.crear(pedido));
    }
}
