package com.soporte.notificaciones.controller;

import com.soporte.notificaciones.entity.Notificacion;
import com.soporte.notificaciones.service.NotificacionService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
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
    public ResponseEntity<?> crear(@RequestBody Notificacion notificacion) {
        try {
            // optional debug
            System.out.println("DEBUG - Notificacion recibida (controller): " + notificacion);

            Notificacion saved = service.crear(notificacion); // service gestiona defaults y save
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> resp = new HashMap<>();
            resp.put("status", "error");
            resp.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
        }
    }

    // Actualizar notificación
    @PutMapping("/{id}")
    public ResponseEntity<Notificacion> actualizar(@PathVariable Long id, @RequestBody Notificacion notificacion) {
        return ResponseEntity.ok(service.actualizar(id, notificacion));
    }

    // Cambiar estado (ENVIADO / LEIDO)
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody EstadoRequest request) {
        try {
            Notificacion.Estado estadoEnum = Notificacion.Estado.valueOf(request.getEstado().toUpperCase());
            Notificacion updated = service.cambiarEstado(id, estadoEnum);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("status", "error");
            resp.put("message", "Estado inválido: " + request.getEstado());
            return ResponseEntity.badRequest().body(resp);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> resp = new HashMap<>();
            resp.put("status", "error");
            resp.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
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
