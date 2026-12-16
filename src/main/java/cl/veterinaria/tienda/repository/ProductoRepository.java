// ============ QUÉ ES ============
// Repositorio: lee y guarda productos (CRUD listo con JpaRepository).
// ============ SE COMUNICA CON ============
// Recibe de: DataLoader, OrdenService, ProductoService
// Llama a:   MySQL (tabla producto), Producto
// ============ DÓNDE ESTÁ ============
// findAll, findById, save, delete -> vienen de JpaRepository

package cl.veterinaria.tienda.repository;

import cl.veterinaria.tienda.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
