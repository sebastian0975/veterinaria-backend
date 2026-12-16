// ============ QUÉ ES ============
// Modelo: tabla "roles" (ADMIN, VENDEDOR, CLIENTE).
// ============ SE COMUNICA CON ============
// Recibe de: DataLoader, RolRepository, Usuario, UsuarioService
// Llama a:   MySQL (tabla roles)
// ============ DÓNDE ESTÁ ============
// campos: id y nombre (único)

package cl.veterinaria.tienda.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre; // ADMIN, VENDEDOR o CLIENTE

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
