// ============ QUÉ ES ============
// Repositorio: lee y guarda órdenes.
// ============ SE COMUNICA CON ============
// Recibe de: OrdenService
// Llama a:   MySQL (tabla boleta), Orden
// ============ DÓNDE ESTÁ ============
// findAll, findById, save, delete -> vienen de JpaRepository

package cl.veterinaria.tienda.repository;

import cl.veterinaria.tienda.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
}
