// ============ QUÉ ES ============
// Lógica de negocio de las compras: calcula el total y descuenta el stock.
// ============ SE COMUNICA CON ============
// Recibe de: OrdenController
// Llama a:   MySQL (a través de los repositorios), DetalleOrden, ItemOrden, Orden, OrdenRepository,
//            Producto, ProductoRepository, Usuario, UsuarioRepository
// ============ DÓNDE ESTÁ ============
// listar() / buscar() -> leer
// crear()        -> @Transactional: crea la orden de la compra
// agregarItems() -> valida stock, descuenta stock, crea detalles y suma el total
// actualizar()   -> devuelve el stock viejo y aplica los productos nuevos
// eliminar()     -> devuelve el stock y borra la orden
// devolverStock() -> suma de nuevo el stock de cada detalle

package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.dto.ItemOrden;
import cl.veterinaria.tienda.model.DetalleOrden;
import cl.veterinaria.tienda.model.Orden;
import cl.veterinaria.tienda.model.Producto;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.OrdenRepository;
import cl.veterinaria.tienda.repository.ProductoRepository;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

// [SERVICIO] Lógica de negocio de las órdenes: total, stock y detalles.
// @Transactional: si algo falla a la mitad, se deshacen todos los cambios (no quedan datos a medias).
@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public OrdenService(OrdenRepository ordenRepository,
                        ProductoRepository productoRepository,
                        UsuarioRepository usuarioRepository) {
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // [LEER - lista] Devuelve todas las órdenes
    public List<Orden> listar() {
        return ordenRepository.findAll();
    }

    // [LEER - uno] Busca una orden por id. Si no existe, responde 404.
    public Orden buscar(Long id) {
        return ordenRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
    }

    // [CREAR] Crea la orden para el usuario que compra, calcula el total y descuenta el stock.
    @Transactional
    public Orden crear(String email, List<ItemOrden> items) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        Orden orden = new Orden();
        orden.setUsuario(usuario);
        orden.setFecha(LocalDateTime.now());
        orden.setTotal(agregarItems(orden, items));

        return ordenRepository.save(orden);
    }

    // [ACTUALIZAR] Reemplaza los productos de una orden.
    // Paso 1: devuelve el stock de los productos antiguos.
    // Paso 2: quita los detalles antiguos (orphanRemoval los borra de la base).
    // Paso 3: aplica los productos nuevos, descuenta su stock y recalcula el total.
    @Transactional
    public Orden actualizar(Long id, List<ItemOrden> items) {
        Orden orden = buscar(id);

        devolverStock(orden);
        orden.getDetalles().clear();
        orden.setTotal(agregarItems(orden, items));

        return ordenRepository.save(orden);
    }

    // [ELIMINAR] Devuelve el stock de la orden y luego la borra (sus detalles se borran juntos)
    @Transactional
    public void eliminar(Long id) {
        Orden orden = buscar(id);
        devolverStock(orden);
        ordenRepository.delete(orden);
    }

    // [VALIDAR + CALCULAR] Revisa cada producto, descuenta stock, crea el detalle y suma el total.
    // Devuelve el total de la orden.
    private double agregarItems(Orden orden, List<ItemOrden> items) {
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La orden no tiene productos");
        }

        double total = 0;

        for (ItemOrden item : items) {
            if (item.productoId() == null || item.cantidad() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto o cantidad inválida");
            }

            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

            if (producto.getStock() < item.cantidad()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Stock insuficiente para " + producto.getNombre());
            }

            // Descuento de stock
            producto.setStock(producto.getStock() - item.cantidad());
            productoRepository.save(producto);

            // Se guarda el precio actual en el detalle para que el historial no cambie después
            DetalleOrden detalle = new DetalleOrden();
            detalle.setOrden(orden);
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            orden.getDetalles().add(detalle);

            total = total + producto.getPrecio() * item.cantidad();
        }

        return total;
    }

    // [VALIDAR - devolver stock] Suma otra vez al stock la cantidad de cada detalle de la orden
    private void devolverStock(Orden orden) {
        for (DetalleOrden detalle : orden.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }
    }
}
