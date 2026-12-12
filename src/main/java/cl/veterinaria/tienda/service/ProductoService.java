package cl.veterinaria.tienda.service;

import cl.veterinaria.tienda.model.Producto;
import cl.veterinaria.tienda.repository.ProductoRepository;
import cl.veterinaria.tienda.util.Validaciones;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// [SERVICIO] Lógica de negocio de los productos.
// El controlador recibe la petición, este servicio valida y habla con la base de datos.
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // [LEER - lista] Devuelve todos los productos
    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    // [LEER - uno] Busca un producto por su id. Si no existe, responde 404.
    public Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    // [CREAR] Valida los datos y guarda un producto nuevo.
    public Producto crear(Producto producto) {
        validar(producto);
        producto.setId(null); // el id lo asigna la base de datos
        return productoRepository.save(producto);
    }

    // [ACTUALIZAR] Busca el producto y cambia sus datos por los nuevos.
    public Producto actualizar(Long id, Producto datos) {
        validar(datos);
        Producto producto = buscar(id);

        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setImagen(datos.getImagen());

        return productoRepository.save(producto);
    }

    // [ELIMINAR] Borra el producto. Si ya está en una orden, la base de datos lo impide
    // y respondemos 409 (conflicto) con un mensaje explicativo.
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        try {
            productoRepository.delete(producto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar un producto que ya está en una orden");
        }
    }

    // [VALIDAR] Reglas de negocio del producto
    private void validar(Producto producto) {
        Validaciones.obligatorio(producto.getNombre(), "El nombre");
        Validaciones.maximo(producto.getNombre(), 100, "El nombre");
        Validaciones.maximo(producto.getDescripcion(), 500, "La descripción");
        Validaciones.noNegativo(producto.getPrecio(), "El precio");
        Validaciones.noNegativo(producto.getStock(), "El stock");
    }
}
