package com.soporte.notificaciones.controller;

import com.soporte.notificaciones.entity.Notificacion;
import com.soporte.notificaciones.service.NotificacionService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:5173", maxAge=3600)
@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

    private final NotificacionService service;

    public NotificacionController(NotificacionService service) {
        this.service = service;
    }

    // Listar todas
    @GetMapping
    public ResponseEntity<List<Notificacion>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    // Listar por ticket
    @GetMapping("/ticket/{idTicket}")
    public ResponseEntity<List<Notificacion>> listarPorTicket(@PathVariable Long idTicket) {
        return ResponseEntity.ok(service.listarPorTicket(idTicket));
    }

    // Listar por cliente
    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Notificacion>> listarPorCliente(@PathVariable Long idCliente) {
        return ResponseEntity.ok(service.listarPorCliente(idCliente));
    }

    // Obtener por ID
    @GetMapping("/{id}")
    public ResponseEntity<Notificacion> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    // Crear notificación
    @PostMapping
    public ResponseEntity<Notificacion> crear(@RequestBody Notificacion notificacion) {
        Notificacion creada = service.crear(notificacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // Actualizar notificación
    @PutMapping("/{id}")
    public ResponseEntity<Notificacion> actualizar(@PathVariable Long id, @RequestBody Notificacion notificacion) {
        return ResponseEntity.ok(service.actualizar(id, notificacion));
    }

    // Cambiar estado (ENVIADO / LEIDO / FALLIDO)
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Notificacion> cambiarEstado(@PathVariable Long id, @RequestBody EstadoRequest request) {
        try {
            Notificacion.Estado estadoEnum = Notificacion.Estado.valueOf(request.getEstado().toUpperCase());
            return ResponseEntity.ok(service.cambiarEstado(id, estadoEnum));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(null); // o lanzar una excepción controlada
        }
    }

    // Eliminar notificación
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // DTO para cambiar estado
    @Setter
    @Getter
    public static class EstadoRequest {
        private String estado;
    }
}
