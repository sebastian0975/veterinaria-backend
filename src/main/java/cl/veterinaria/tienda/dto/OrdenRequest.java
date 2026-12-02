package cl.veterinaria.tienda.dto;

import java.util.List;

public record OrdenRequest(List<ItemOrden> items) {
}
