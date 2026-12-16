// ============ QUÉ ES ============
// Pruebas unitarias (JUnit + Mockito) de ProductoService.
// ============ SE COMUNICA CON ============
// Recibe de: Maven (mvn test)
// Llama a:   ProductoService, Categoria, Producto, ProductoRepository
// ============ DÓNDE ESTÁ ============
// @Test crearConPrecioNegativoLanzaError()
// @Test crearGuardaUnProductoValido()
// @Test eliminarProductoEnOrdenLanzaConflicto()
// @Test crearSinCodigoLanzaError()
// @Test crearSinCategoriaLanzaError()

package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.model.Categoria;
import cl.veterinaria.tienda.model.Producto;
import cl.veterinaria.tienda.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// [PRUEBAS] Pruebas unitarias de las reglas de los productos.
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    // [PRUEBA - VALIDAR] Un precio negativo se rechaza con 400 y no se guarda nada
    @Test
    void crearConPrecioNegativoLanzaError() {
        // PREPARAR
        Producto producto = new Producto();
        producto.setCodigo("COL001");
        producto.setNombre("Collar");
        producto.setPrecio(-1);
        producto.setStock(5);
        producto.setCategoria(categoria());

        // EJECUTAR y COMPROBAR
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> productoService.crear(producto));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    // [PRUEBA - CREAR] Un producto válido se guarda y devuelve el mismo producto
    @Test
    void crearGuardaUnProductoValido() {
        Producto producto = new Producto();
        producto.setCodigo("COL001");
        producto.setNombre("Collar");
        producto.setPrecio(5990);
        producto.setStock(10);
        producto.setCategoria(categoria());

        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        Producto guardado = productoService.crear(producto);

        assertEquals("Collar", guardado.getNombre());
        verify(productoRepository).save(producto);
    }

    // [PRUEBA - ELIMINAR] Si el producto está en una orden, responde 409 (conflicto)
    @Test
    void eliminarProductoEnOrdenLanzaConflicto() {
        // PREPARAR: la base de datos impide borrar porque hay una orden asociada
        Producto producto = new Producto();
        producto.setId(3L);

        when(productoRepository.findById(3L)).thenReturn(Optional.of(producto));
        doThrow(new DataIntegrityViolationException("producto en orden"))
                .when(productoRepository).delete(producto);

        // EJECUTAR y COMPROBAR
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> productoService.eliminar(3L));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    // [PRUEBA - VALIDAR] Un producto sin código se rechaza con 400
    @Test
    void crearSinCodigoLanzaError() {
        Producto producto = new Producto();
        producto.setNombre("Collar");
        producto.setPrecio(5990);
        producto.setStock(10);
        producto.setCategoria(categoria());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> productoService.crear(producto));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    // [PRUEBA - VALIDAR] Un producto sin categoría se rechaza con 400
    @Test
    void crearSinCategoriaLanzaError() {
        Producto producto = new Producto();
        producto.setCodigo("COL001");
        producto.setNombre("Collar");
        producto.setPrecio(5990);
        producto.setStock(10);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> productoService.crear(producto));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    // Crea una categoría de ejemplo para los productos de las pruebas
    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Accesorios");
        return categoria;
    }
}
