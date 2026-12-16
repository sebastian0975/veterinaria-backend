// ============ QUÉ ES ============
// Modelo: tabla "boleta" (una compra).
// ============ SE COMUNICA CON ============
// Recibe de: DetalleOrden, OrdenController, OrdenRepository, OrdenService
// Llama a:   MySQL (tabla boleta), DetalleOrden, Usuario
// ============ DÓNDE ESTÁ ============
// campos: fecha y total
// @ManyToOne usuario -> quién compró
// @OneToMany detalles -> productos de la compra (orphanRemoval)

package cl.veterinaria.tienda.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// [MODELO] Una orden (boleta) de compra. Se guarda en la tabla "boleta".
@Entity
@Table(name = "boleta")
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;

    private double total;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // [MODELO] Los productos de la orden.
    // orphanRemoval = true: si se saca un detalle de la lista, se borra de la base de datos.
    // Sin esto, al editar una orden quedarían los productos viejos guardados.
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleOrden> detalles = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public List<DetalleOrden> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleOrden> detalles) { this.detalles = detalles; }
}
