// ============ QUÉ ES ============
// Rutas de /api/v1/productos (CRUD de productos).
// ============ SE COMUNICA CON ============
// Recibe de: frontend (services/api.js)
// Llama a:   Producto, ProductoService
// ============ DÓNDE ESTÁ ============
// listar()     -> GET    (pública)
// buscar()     -> GET /{id} (pública)
// crear()      -> POST   (solo ADMIN)
// actualizar() -> PUT /{id} (solo ADMIN)
// eliminar()   -> DELETE /{id} (solo ADMIN)

package cl.veterinaria.tienda.controller;

import cl.veterinaria.tienda.model.Producto;
import cl.veterinaria.tienda.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// [CONTROLADOR] Rutas de /api/v1/productos. No tiene lógica: solo llama al servicio.
// Los permisos por rol están en SecurityConfig.
@Tag(name = "productos", description = "Catálogo de productos de la tienda")
@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // [LEER - lista] Devuelve todos los productos. Ruta pública.
    @Operation(summary = "Listar productos", description = "Devuelve todos los productos. No requiere token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos")
    })
    @GetMapping
    public List<Producto> listar() {
        return productoService.listar();
    }

    // [LEER - uno] Devuelve un producto por su id. Ruta pública.
    @Operation(summary = "Ver un producto", description = "Devuelve un producto según su id. No requiere token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no existe")
    })
    @GetMapping("/{id}")
    public Producto buscar(@PathVariable Long id) {
        return productoService.buscar(id);
    }

    // [CREAR] Crea un producto. Solo ADMIN.
    @Operation(summary = "Crear producto", description = "Crea un producto nuevo. Solo administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@RequestBody Producto producto) {
        return productoService.crear(producto);
    }

    // [ACTUALIZAR] Cambia los datos de un producto. Solo ADMIN.
    @Operation(summary = "Actualizar producto", description = "Cambia los datos de un producto. Solo administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Producto no existe")
    })
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Long id, @RequestBody Producto producto) {
        return productoService.actualizar(id, producto);
    }

    // [ELIMINAR] Borra un producto. Solo ADMIN. Si está en una orden, responde 409.
    @Operation(summary = "Eliminar producto", description = "Borra un producto. Si ya está en una orden, no se puede borrar.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "401", description = "Sin token válido"),
            @ApiResponse(responseCode = "403", description = "Sin permiso"),
            @ApiResponse(responseCode = "404", description = "Producto no existe"),
            @ApiResponse(responseCode = "409", description = "Producto está en una orden")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}
