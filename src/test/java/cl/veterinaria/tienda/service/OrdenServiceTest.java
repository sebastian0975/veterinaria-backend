// ============ QUÉ ES ============
// Pruebas unitarias (JUnit + Mockito) de OrdenService.
// ============ SE COMUNICA CON ============
// Recibe de: Maven (mvn test)
// Llama a:   OrdenService, DetalleOrden, ItemOrden, Orden, OrdenRepository, Producto,
//            ProductoRepository, Usuario, UsuarioRepository
// ============ DÓNDE ESTÁ ============
// @Test crearCalculaTotalYDescuentaStock()
// @Test crearConStockInsuficienteLanzaErrorYNoGuarda()
// @Test eliminarDevuelveElStock()

package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.dto.ItemOrden;
import cl.veterinaria.tienda.model.Orden;
import cl.veterinaria.tienda.model.Producto;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.OrdenRepository;
import cl.veterinaria.tienda.repository.ProductoRepository;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// [PRUEBAS] Pruebas unitarias de la lógica de órdenes.
// Cada prueba sigue 3 pasos: PREPARAR (datos falsos), EJECUTAR (llamar al método), COMPROBAR (assert).
// Los repositorios son "falsos" (@Mock), así no se necesita MySQL para probar.
@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository ordenRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private OrdenService ordenService;

    // [PRUEBA - CREAR] Una compra calcula el total y descuenta el stock
    @Test
    void crearCalculaTotalYDescuentaStock() {
        // PREPARAR
        Usuario cliente = new Usuario();
        cliente.setEmail("cliente@duoc.cl");

        Producto collar = new Producto();
        collar.setId(1L);
        collar.setNombre("Collar");
        collar.setPrecio(5000);
        collar.setStock(10);

        when(usuarioRepository.findByEmail("cliente@duoc.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(collar));
        when(ordenRepository.save(any(Orden.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // EJECUTAR: compra 2 collares
        Orden orden = ordenService.crear("cliente@duoc.cl", List.of(new ItemOrden(1L, 2)));

        // COMPROBAR
        assertEquals(10000, orden.getTotal());
        assertEquals(8, collar.getStock());
    }

    // [PRUEBA - CREAR] Si no hay stock suficiente, la orden no se guarda
    @Test
    void crearConStockInsuficienteLanzaErrorYNoGuarda() {
        // PREPARAR: solo queda 1 unidad
        Usuario cliente = new Usuario();
        cliente.setEmail("cliente@duoc.cl");

        Producto shampoo = new Producto();
        shampoo.setId(2L);
        shampoo.setNombre("Shampoo");
        shampoo.setPrecio(6990);
        shampoo.setStock(1);

        when(usuarioRepository.findByEmail("cliente@duoc.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(shampoo));

        // EJECUTAR y COMPROBAR: pide 2 y debe fallar con error
        assertThrows(ResponseStatusException.class,
                () -> ordenService.crear("cliente@duoc.cl", List.of(new ItemOrden(2L, 2))));
        verify(ordenRepository, never()).save(any(Orden.class));
    }

    // [PRUEBA - ELIMINAR] Al borrar una orden, el stock vuelve a su valor anterior
    @Test
    void eliminarDevuelveElStock() {
        // PREPARAR: una orden con 2 unidades de un producto que hoy tiene stock 8
        Producto producto = new Producto();
        producto.setId(3L);
        producto.setStock(8);

        Orden orden = new Orden();
        orden.setId(10L);
        cl.veterinaria.tienda.model.DetalleOrden detalle = new cl.veterinaria.tienda.model.DetalleOrden();
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        orden.getDetalles().add(detalle);

        when(ordenRepository.findById(10L)).thenReturn(Optional.of(orden));

        // EJECUTAR
        ordenService.eliminar(10L);

        // COMPROBAR: el stock vuelve a 10 y la orden se borra
        assertEquals(10, producto.getStock());
        verify(ordenRepository).delete(orden);
    }
}
