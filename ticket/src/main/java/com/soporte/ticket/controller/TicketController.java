package com.soporte.ticket.controller;

import com.soporte.ticket.entity.Ticket;
import com.soporte.ticket.repository.TicketRepository;
import com.soporte.ticket.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listar(@RequestParam(required = false) String estado) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            List<Ticket> tickets;

            if (estado != null && !estado.isEmpty()) {
                Ticket.Estado enumEstado;
                try {
                    enumEstado = Ticket.Estado.valueOf(estado.toUpperCase());
                } catch (IllegalArgumentException ex) {
                    respuesta.put("status", "error");
                    respuesta.put("message", "Estado inválido: " + estado);
                    return ResponseEntity.badRequest().body(respuesta);
                }
                tickets = service.listarTicketsPorEstado(enumEstado);
            } else {
                tickets = service.listarTickets();
            }

            respuesta.put("status", "success");
            respuesta.put("tickets", tickets);
            return ResponseEntity.ok(respuesta);

        } catch (Exception e) {
            e.printStackTrace();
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
            Ticket creado = service.crearTicket(t);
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
            ticket.setEstado(Ticket.Estado.EN_PROCESO);
            respuesta.put("status", "success");
            respuesta.put("message", "Ticket asignado correctamente");
            respuesta.put("ticket", ticket);
            return ResponseEntity.ok(respuesta);

        } catch (RuntimeException e) {
            // Fallback: si falla el microservicio de agentes
            Ticket ticket = service.obtenerPorId(id);
            respuesta.put("status", "warning");
            respuesta.put("message", "No se pudo asignar el agente, pero el ticket sigue disponible");
            respuesta.put("ticket", ticket);
            return ResponseEntity.status(HttpStatus.OK).body(respuesta);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Ticket t) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            // Obtener ticket existente
            Ticket existente = service.obtenerPorId(id);

            // Actualizar campos necesarios
            existente.setDescripcion(t.getDescripcion());
            existente.setCategoria(t.getCategoria());
            existente.setPrioridad(t.getPrioridad());
            existente.setEstado(t.getEstado()); // opcional si quieres permitir cambiar estado
            existente.setIdAgente(t.getIdAgente()); // opcional si quieres permitir cambiar agente

            // Guardar cambios usando un método de actualización
            Ticket actualizado = service.actualizar(existente);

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

    @PatchMapping("/{id}/cerrar")
    public ResponseEntity<Map<String, Object>> cerrarTicket(@PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Ticket ticket = service.cerrarTicket(id);
            respuesta.put("status", "success");
            respuesta.put("message", "Ticket cerrado correctamente");
            respuesta.put("ticket", ticket);
            return ResponseEntity.ok(respuesta);
        } catch (RuntimeException e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }
}
