// ============ QUÉ ES ============
// DTO: lista de productos de una compra.
// ============ SE COMUNICA CON ============
// Recibe de: OrdenController
// Llama a:   ItemOrden
// ============ DÓNDE ESTÁ ============
// items -> lista de ItemOrden

package cl.veterinaria.tienda.dto;

import java.util.List;

public record OrdenRequest(List<ItemOrden> items) {
}
