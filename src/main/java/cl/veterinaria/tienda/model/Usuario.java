// ============ QUÉ ES ============
// Modelo: tabla "usuario".
// ============ SE COMUNICA CON ============
// Recibe de: AuthService, DataLoader, Orden, OrdenService, UsuarioController, UsuarioRepository,
//            UsuarioService
// Llama a:   MySQL (tabla usuario), Rol
// ============ DÓNDE ESTÁ ============
// campos: run, nombre, apellidos, email, password, region, comuna, direccion
// @JsonIgnore password -> la contraseña nunca sale en las respuestas
// @ManyToOne rol -> cada usuario tiene un rol

package cl.veterinaria.tienda.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;

// [MODELO] Un usuario se guarda como una fila en la tabla "usuario".
// Los datos que pide el cliente: RUN, nombre, apellidos, correo, región, comuna y dirección.
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // RUN chileno sin puntos ni guion (ej: 190110222). Es único: no pueden existir dos iguales.
    @Column(nullable = false, unique = true, length = 9)
    private String run;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // La contraseña se guarda cifrada y nunca se envía en las respuestas (@JsonIgnore)
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 100)
    private String region;

    @Column(nullable = false, length = 100)
    private String comuna;

    @Column(nullable = false, length = 300)
    private String direccion;

    // Fecha de nacimiento (opcional)
    private LocalDate fechaNacimiento;

    @ManyToOne
    @JoinColumn(name = "rol_id", nullable = false)
    private Rol rol;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRun() { return run; }
    public void setRun(String run) { this.run = run; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}
