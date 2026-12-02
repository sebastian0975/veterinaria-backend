package cl.veterinaria.tienda.repository;

import cl.veterinaria.tienda.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
}
