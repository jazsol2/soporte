package com.tigo.soporte_clientes.controller;

import com.tigo.soporte_clientes.entity.Cliente;
import com.tigo.soporte_clientes.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173", maxAge=3600)
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    // Listar solo clientes activos
    @GetMapping
    public List<Cliente> listarActivos() {
        return service.listarActivos();
    }

    // Obtener cliente solo si está ACTIVO
    @GetMapping("/{id}")
    public Cliente obtenerPorId(@PathVariable Long id) {
        return service.obtenerActivoPorId(id);
    }

    // Obtener cliente por número de documento (solo activos)
    @GetMapping("/documento/{numDocumento}")
    public Cliente obtenerPorDocumento(@PathVariable String numDocumento) {
        return service.obtenerPorDocumento(numDocumento)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado o inactivo"));
    }

    // Crear cliente
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente crear(@Valid @RequestBody Cliente cliente) {
        return service.crear(cliente);
    }

    // Actualizar cliente (no permite modificar estado directamente)
    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Long id, @Valid @RequestBody Cliente cliente) {
        return service.actualizar(id, cliente);
    }

    // Cambiar estado manualmente (ACTIVO / INACTIVO)
    @PatchMapping("/{id}/estado")
    public Cliente cambiarEstado(@PathVariable Long id,
                                 @RequestBody EstadoRequest request) {
        Cliente.Estado estadoEnum;
        try {
            estadoEnum = Cliente.Estado.valueOf(request.getEstado().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido: solo ACTIVO o INACTIVO");
        }
        return service.actualizarEstado(id, estadoEnum);
    }

    // Obtener el estado de un cliente
    @GetMapping("/{id}/estado")
    public String obtenerEstado(@PathVariable Long id) {
        Cliente cliente = service.obtenerActivoPorId(id);
        return cliente.getEstado().name(); // devuelve "ACTIVO" o "INACTIVO"
    }

    // Clase para recibir el JSON en PATCH /estado
    public static class EstadoRequest {
        private String estado;

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }
    }
}
