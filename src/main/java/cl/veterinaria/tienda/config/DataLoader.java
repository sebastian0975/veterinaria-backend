// ============ QUÉ ES ============
// Datos de prueba: roles, usuarios, categorías y productos al arrancar.
// ============ SE COMUNICA CON ============
// Recibe de: Spring (se ejecuta al iniciar)
// Llama a:   MySQL (a través de los repositorios), Categoria, CategoriaRepository, Producto,
//            ProductoRepository, Rol, RolRepository, Usuario, UsuarioRepository
// ============ DÓNDE ESTÁ ============
// run()          -> solo carga si no hay roles (no duplica datos)
// crearRol / crearUsuario / crearCategoria / crearProducto -> guardan cada dato

package cl.veterinaria.tienda.config;

import cl.veterinaria.tienda.model.Categoria;
import cl.veterinaria.tienda.model.Producto;
import cl.veterinaria.tienda.model.Rol;
import cl.veterinaria.tienda.model.Usuario;
import cl.veterinaria.tienda.repository.CategoriaRepository;
import cl.veterinaria.tienda.repository.ProductoRepository;
import cl.veterinaria.tienda.repository.RolRepository;
import cl.veterinaria.tienda.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// [DATOS DE PRUEBA] Se ejecuta al arrancar el backend.
// Solo carga datos si la tabla de roles está vacía, así no los duplica en cada arranque.
@Component
public class DataLoader implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(RolRepository rolRepository,
                      UsuarioRepository usuarioRepository,
                      ProductoRepository productoRepository,
                      CategoriaRepository categoriaRepository,
                      PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (rolRepository.count() > 0) {
            return; // ya hay datos
        }

        Rol admin = crearRol("ADMIN");
        Rol vendedor = crearRol("VENDEDOR");
        Rol cliente = crearRol("CLIENTE");

        // RUN válidos (dígito verificador correcto), correos permitidos y contraseñas de 4 a 10 caracteres
        crearUsuario("190110222", "Administrador", "Tienda", "admin@duoc.cl", "admin123",
                "Región Metropolitana de Santiago", "Cerrillos", "Av. Principal 100", admin);
        crearUsuario("123456785", "Vendedor", "Tienda", "vendedor@duoc.cl", "vend123",
                "Región Metropolitana de Santiago", "Cerrillos", "Av. Principal 200", vendedor);
        crearUsuario("135792462", "Cliente", "Prueba", "cliente@duoc.cl", "cliente123",
                "Región Metropolitana de Santiago", "Cerrillos", "Calle Falsa 123", cliente);

        Categoria alimentos = crearCategoria("Alimentos");
        Categoria medicamentos = crearCategoria("Medicamentos");
        Categoria higiene = crearCategoria("Higiene");

        crearProducto("ALI001", "Alimento perro adulto 15kg", "Alimento seco para perros adultos", 32990, 20, 5, alimentos);
        crearProducto("ALI002", "Alimento gato 3kg", "Alimento seco para gatos", 12990, 15, 5, alimentos);
        crearProducto("MED001", "Pastilla antipulgas", "Protección mensual contra pulgas", 8990, 30, 10, medicamentos);
        crearProducto("HIG001", "Shampoo medicado", "Para pieles sensibles", 6990, 25, 5, higiene);
    }

    // [CREAR - dato inicial] Guarda un rol
    private Rol crearRol(String nombre) {
        Rol rol = new Rol();
        rol.setNombre(nombre);
        return rolRepository.save(rol);
    }

    // [CREAR - dato inicial] Guarda un usuario con contraseña cifrada
    private void crearUsuario(String run, String nombre, String apellidos, String email, String password,
                              String region, String comuna, String direccion, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRegion(region);
        usuario.setComuna(comuna);
        usuario.setDireccion(direccion);
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
    }

    // [CREAR - dato inicial] Guarda una categoría
    private Categoria crearCategoria(String nombre) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        return categoriaRepository.save(categoria);
    }

    // [CREAR - dato inicial] Guarda un producto
    private void crearProducto(String codigo, String nombre, String descripcion, int precio, int stock,
                               int stockCritico, Categoria categoria) {
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setStockCritico(stockCritico);
        producto.setCategoria(categoria);
        productoRepository.save(producto);
    }
}
