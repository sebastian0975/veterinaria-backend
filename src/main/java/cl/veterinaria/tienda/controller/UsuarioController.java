// ============ QUÉ ES ============
// Rutas de /api/v1/usuarios (CRUD de usuarios, solo ADMIN).
// ============ SE COMUNICA CON ============
// Recibe de: frontend (services/api.js)
// Llama a:   Usuario, UsuarioRequest, UsuarioService
// ============ DÓNDE ESTÁ ============
// listar() / buscar() -> GET
// crear()      -> POST
// actualizar() -> PUT /{id}
// eliminar()   -> DELETE /{id}

package cl.veterinaria.tienda.controller;

import cl.veterinaria.tienda.dto.UsuarioRequest;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// [CONTROLADOR] Rutas de /api/v1/usuarios. Solo ADMIN (ver SecurityConfig). No tiene lógica.
@Tag(name = "usuarios", description = "Administración de usuarios (solo administrador)")
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // [LEER - lista]
    @Operation(summary = "Listar usuarios", description = "Devuelve todos los usuarios. Sin contraseña.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso")
    })
    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listar();
    }

    // [LEER - uno]
    @Operation(summary = "Ver un usuario", description = "Devuelve un usuario según su id. Sin contraseña.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Usuario no existe")
    })
    @GetMapping("/{id}")
    public Usuario buscar(@PathVariable Long id) {
        return usuarioService.buscar(id);
    }

    // [CREAR] El administrador crea un usuario y elige su tipo (ADMIN, VENDEDOR o CLIENTE).
    @Operation(summary = "Crear usuario", description = "Crea un usuario con todos sus datos y el tipo elegido.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "409", description = "Correo o RUN ya existen")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@RequestBody UsuarioRequest datos) {
        return usuarioService.crear(datos);
    }

    // [ACTUALIZAR] Cambia los datos personales. El RUN, la contraseña y el rol no cambian.
    @Operation(summary = "Actualizar usuario", description = "Cambia nombre, apellidos, correo, región, comuna y dirección.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Usuario no existe"),
            @ApiResponse(responseCode = "409", description = "Correo ya existe")
    })
    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Long id, @RequestBody Usuario datos) {
        return usuarioService.actualizar(id, datos);
    }

    // [ELIMINAR]
    @Operation(summary = "Eliminar usuario", description = "Borra un usuario. Si tiene órdenes, no se puede borrar.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Usuario no existe"),
            @ApiResponse(responseCode = "409", description = "Usuario tiene órdenes")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
    }
}
