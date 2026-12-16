// ============ QUÉ ES ============
// Modelo: tabla "producto".
// ============ SE COMUNICA CON ============
// Recibe de: DataLoader, DetalleOrden, OrdenService, ProductoController, ProductoRepository,
//            ProductoService
// Llama a:   MySQL (tabla producto), Categoria
// ============ DÓNDE ESTÁ ============
// campos: codigo, nombre, descripcion, precio, stock, stockCritico, imagen
// @ManyToOne categoria -> cada producto tiene una categoría

package cl.veterinaria.tienda.model;

import jakarta.persistence.*;

// [MODELO] Cada objeto Producto se guarda como una fila en la tabla "producto"
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código del producto (mínimo 3 caracteres)
    @Column(length = 50)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private double precio;

    @Column(nullable = false)
    private int stock;

    // Cuando el stock es igual o menor a este número, el producto está en stock crítico (opcional, 0 = sin alerta)
    private int stockCritico;

    // Ruta o dirección web de la imagen del producto (opcional)
    private String imagen;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getStockCritico() { return stockCritico; }
    public void setStockCritico(int stockCritico) { this.stockCritico = stockCritico; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
