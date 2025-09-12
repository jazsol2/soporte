package com.soporte.ticket.controller;

import com.soporte.ticket.entity.Ticket;
import com.soporte.ticket.service.TicketService;
import com.soporte.ticket.exception.GlobalExceptionHandler.RecursoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listar() {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            List<Ticket> tickets = service.listar();
            respuesta.put("status", "success");
            respuesta.put("tickets", tickets);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Ticket ticket = service.obtenerPorId(id);
            respuesta.put("status", "success");
            respuesta.put("ticket", ticket);
            return ResponseEntity.ok(respuesta);
        } catch (RuntimeException e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Ticket t) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Ticket creado = service.crear(t);
            respuesta.put("status", "success");
            respuesta.put("message", "Ticket creado correctamente");
            respuesta.put("ticket", creado);
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        } catch (RuntimeException e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }

    @PatchMapping("/{id}/asignar/{idAgente}")
    public ResponseEntity<Map<String, Object>> asignarAgente(@PathVariable Long id, @PathVariable Long idAgente) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Ticket ticket = service.asignarAgente(id, idAgente);
            respuesta.put("status", "success");
            respuesta.put("message", "Ticket asignado correctamente");
            respuesta.put("ticket", ticket);
            return ResponseEntity.ok(respuesta);
        } catch (RuntimeException e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Ticket t) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Ticket actualizado = service.actualizar(id, t);
            respuesta.put("status", "success");
            respuesta.put("message", "Ticket actualizado correctamente");
            respuesta.put("ticket", actualizado);
            return ResponseEntity.ok(respuesta);
        } catch (RuntimeException e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            boolean eliminado = service.eliminar(id);
            if (!eliminado) {
                throw new RecursoNoEncontradoException("Ticket con id " + id + " no encontrado");
            }
            respuesta.put("status", "success");
            respuesta.put("message", "Ticket eliminado correctamente");
            return ResponseEntity.ok(respuesta);
        } catch (RuntimeException e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
        }
    }
}
