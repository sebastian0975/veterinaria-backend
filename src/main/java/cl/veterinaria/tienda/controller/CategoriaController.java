// ============ QUÉ ES ============
// Ruta de /api/v1/categorias: lista las categorías.
// ============ SE COMUNICA CON ============
// Recibe de: frontend (services/api.js)
// Llama a:   Categoria, CategoriaRepository
// ============ DÓNDE ESTÁ ============
// listar() -> GET (pública)

package cl.veterinaria.tienda.controller;

import cl.veterinaria.tienda.model.Categoria;
import cl.veterinaria.tienda.repository.CategoriaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [CONTROLADOR] Rutas de /api/v1/categorias. Solo sirve para listar las categorías de los productos.
@Tag(name = "categorias", description = "Categorías de los productos")
@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // [LEER - lista] Devuelve todas las categorías. Ruta pública.
    @Operation(summary = "Listar categorías", description = "Devuelve todas las categorías. No requiere token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de categorías")
    })
    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }
}
