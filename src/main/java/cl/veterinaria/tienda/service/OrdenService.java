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

    public List<Orden> listar() {
        return ordenRepository.findAll();
    }

    public Orden buscar(Long id) {
        return ordenRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
    }

    // Crea la orden, calcula el total y descuenta el stock
    @Transactional
    public Orden crear(String email, List<ItemOrden> items) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        Orden orden = new Orden();
        orden.setUsuario(usuario);
        orden.setFecha(LocalDateTime.now());

        int total = agregarItems(orden, items);
        orden.setTotal(total);
        return ordenRepository.save(orden);
    }

    // Cambia los productos de una orden: primero devuelve el stock anterior y luego aplica los nuevos
    @Transactional
    public Orden actualizar(Long id, List<ItemOrden> items) {
        Orden orden = buscar(id);

        devolverStock(orden);
        orden.getDetalles().clear();

        int total = agregarItems(orden, items);
        orden.setTotal(total);
        return ordenRepository.save(orden);
    }

    // Borra la orden y devuelve el stock de sus productos
    @Transactional
    public void eliminar(Long id) {
        Orden orden = buscar(id);
        devolverStock(orden);
        ordenRepository.delete(orden);
    }

    // Revisa los items, descuenta el stock y agrega los detalles a la orden. Devuelve el total.
    private int agregarItems(Orden orden, List<ItemOrden> items) {
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La orden no tiene productos");
        }

        int total = 0;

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

            producto.setStock(producto.getStock() - item.cantidad());
            productoRepository.save(producto);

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

    // Suma al stock la cantidad de cada producto de la orden
    private void devolverStock(Orden orden) {
        for (DetalleOrden detalle : orden.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }
    }
}