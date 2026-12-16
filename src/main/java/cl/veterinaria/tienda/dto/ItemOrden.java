// ============ QUÉ ES ============
// DTO: un producto y su cantidad dentro de una compra.
// ============ SE COMUNICA CON ============
// Recibe de: OrdenRequest, OrdenService
// Llama a:   nadie (solo guarda datos)
// ============ DÓNDE ESTÁ ============
// productoId y cantidad

package cl.veterinaria.tienda.dto;

public record ItemOrden(Long productoId, int cantidad) {
}
