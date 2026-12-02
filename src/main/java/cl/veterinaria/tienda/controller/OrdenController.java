package cl.veterinaria.tienda.controller;

import cl.veterinaria.tienda.dto.OrdenRequest;
import cl.veterinaria.tienda.model.Orden;
import cl.veterinaria.tienda.service.OrdenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @GetMapping
    public List<Orden> listar() {
        return ordenService.listar();
    }

    @GetMapping("/{id}")
    public Orden buscar(@PathVariable Long id) {
        return ordenService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Orden crear(@RequestBody OrdenRequest datos, Authentication autenticacion) {
        return ordenService.crear(autenticacion.getName(), datos.items());
    }

    @PutMapping("/{id}")
    public Orden actualizar(@PathVariable Long id, @RequestBody OrdenRequest datos) {
        return ordenService.actualizar(id, datos.items());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        ordenService.eliminar(id);
    }
}