// ============ QUÉ ES ============
// Repositorio: lee y guarda categorías.
// ============ SE COMUNICA CON ============
// Recibe de: CategoriaController, DataLoader
// Llama a:   MySQL (tabla categoria), Categoria
// ============ DÓNDE ESTÁ ============
// findAll, findById, save, delete -> vienen de JpaRepository

package cl.veterinaria.tienda.repository;

import cl.veterinaria.tienda.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
