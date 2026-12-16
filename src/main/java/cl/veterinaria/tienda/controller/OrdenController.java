// ============ QUÉ ES ============
// Rutas de /api/v1/ordenes (compras).
// ============ SE COMUNICA CON ============
// Recibe de: frontend (services/api.js)
// Llama a:   Orden, OrdenRequest, OrdenService
// ============ DÓNDE ESTÁ ============
// listar() / buscar() -> GET (ADMIN y VENDEDOR)
// crear()      -> POST (CLIENTE y ADMIN); el token dice quién compra
// actualizar() -> PUT /{id} (solo ADMIN)
// eliminar()   -> DELETE /{id} (solo ADMIN)

package cl.veterinaria.tienda.controller;

import cl.veterinaria.tienda.dto.OrdenRequest;
import cl.veterinaria.tienda.model.Orden;
import cl.veterinaria.tienda.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// [CONTROLADOR] Rutas de /api/v1/ordenes. No tiene lógica: solo llama al servicio.
@Tag(name = "ordenes", description = "Compras (boletas) de los clientes")
@RestController
@RequestMapping("/api/v1/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    // [LEER - lista] Solo ADMIN y VENDEDOR
    @Operation(summary = "Listar órdenes", description = "Devuelve todas las órdenes. Administrador y vendedor.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de órdenes"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso")
    })
    @GetMapping
    public List<Orden> listar() {
        return ordenService.listar();
    }

    // [LEER - uno] Solo ADMIN y VENDEDOR
    @Operation(summary = "Ver una orden", description = "Devuelve una orden con sus productos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden encontrada"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Orden no existe")
    })
    @GetMapping("/{id}")
    public Orden buscar(@PathVariable Long id) {
        return ordenService.buscar(id);
    }

    // [CREAR] Compra. CLIENTE y ADMIN. El token dice quién compra.
    @Operation(summary = "Crear orden (compra)",
            description = "Crea una compra con los productos enviados. Calcula el total y descuenta el stock.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compra creada"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente o datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Producto no existe")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Orden crear(@RequestBody OrdenRequest datos, Authentication autenticacion) {
        return ordenService.crear(autenticacion.getName(), datos.items());
    }

    // [ACTUALIZAR] Reemplaza los productos de una orden. Solo ADMIN.
    @Operation(summary = "Actualizar orden", description = "Reemplaza los productos de una orden y ajusta el stock.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden actualizada"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente o datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Orden no existe")
    })
    @PutMapping("/{id}")
    public Orden actualizar(@PathVariable Long id, @RequestBody OrdenRequest datos) {
        return ordenService.actualizar(id, datos.items());
    }

    // [ELIMINAR] Borra la orden y devuelve el stock. Solo ADMIN.
    @Operation(summary = "Eliminar orden", description = "Borra la orden y devuelve el stock de sus productos.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Orden eliminada"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Orden no existe")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        ordenService.eliminar(id);
    }
}
