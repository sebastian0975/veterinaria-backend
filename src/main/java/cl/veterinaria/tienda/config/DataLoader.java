package cl.veterinaria.tienda.config;

import cl.veterinaria.tienda.model.Producto;
import cl.veterinaria.tienda.model.Rol;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.ProductoRepository;
import cl.veterinaria.tienda.repository.RolRepository;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Carga los datos iniciales la primera vez que se ejecuta el backend
@Component
public class DataLoader implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(RolRepository rolRepository,
                      UsuarioRepository usuarioRepository,
                      ProductoRepository productoRepository,
                      PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (rolRepository.count() > 0) {
            return;
        }

        Rol admin = crearRol("ADMIN");
        Rol vendedor = crearRol("VENDEDOR");
        Rol cliente = crearRol("CLIENTE");

        crearUsuario("Administrador", "admin@vet.cl", "admin123", admin);
        crearUsuario("Vendedor", "vendedor@vet.cl", "vendedor123", vendedor);
        crearUsuario("Cliente", "cliente@vet.cl", "cliente123", cliente);

        crearProducto("Alimento perro adulto 15kg", "Alimento seco para perros adultos", 32990, 20);
        crearProducto("Alimento gato 3kg", "Alimento seco para gatos", 12990, 15);
        crearProducto("Pastilla antipulgas", "Protección mensual contra pulgas", 8990, 30);
        crearProducto("Shampoo medicado", "Para pieles sensibles", 6990, 25);
    }

    private Rol crearRol(String nombre) {
        Rol rol = new Rol();
        rol.setNombre(nombre);
        return rolRepository.save(rol);
    }

    private void crearUsuario(String nombre, String email, String password, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
    }

    private void crearProducto(String nombre, String descripcion, int precio, int stock) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        productoRepository.save(producto);
    }
}
