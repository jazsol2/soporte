package com.soporte.agente_soporte.controller;

import com.soporte.agente_soporte.entity.AgenteSoporte;
import com.soporte.agente_soporte.service.AgenteSoporteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
@RestController
@RequestMapping("/agentes")
public class AgenteSoporteController {

    private final AgenteSoporteService service;

    public AgenteSoporteController(AgenteSoporteService service) {
        this.service = service;
    }

    // Listar solo activos
    @GetMapping
    public List<AgenteSoporte> listarActivos() {
        return service.listarActivos();
    }

    // Obtener por ID
    @GetMapping("/{id}")
    public AgenteSoporte obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    // Crear nuevo agente
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenteSoporte crear(@RequestBody AgenteSoporte agente) {
        return service.crear(agente);
    }

    // Actualizar agente
    @PutMapping("/{id}")
    public AgenteSoporte actualizar(@PathVariable Long id, @RequestBody AgenteSoporte agente) {
        return service.actualizar(id, agente);
    }

    // Cambiar estado (ACTIVO / INACTIVO)
    @RequestMapping(value = "/{id}/estado", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<Map<String, Object>> cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            AgenteSoporte.Estado nuevoEstado = AgenteSoporte.Estado.valueOf(estado.toUpperCase());
            service.cambiarEstado(id, nuevoEstado);

            respuesta.put("status", "success");
            respuesta.put("message", "Estado del agente con id " + id + " actualizado a " + estado.toUpperCase());
            return ResponseEntity.ok(respuesta);

        } catch (IllegalArgumentException e) {
            respuesta.put("status", "error");
            respuesta.put("message", "Estado inválido. Solo se permite ACTIVO o INACTIVO.");
            return ResponseEntity.badRequest().body(respuesta);
        } catch (Exception e) {
            respuesta.put("status", "error");
            respuesta.put("message", "Error al actualizar el estado del agente.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }

    // Desactivar agente (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            service.eliminar(id);
            respuesta.put("status", "success");
            respuesta.put("message", "Agente con id " + id + " eliminado correctamente");
            return ResponseEntity.ok(respuesta); // 200 OK
        } catch (IllegalArgumentException e) {
            respuesta.put("status", "error");
            respuesta.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta); // 404 Not Found
        } catch (Exception e) {
            respuesta.put("status", "error");
            respuesta.put("message", "No se pudo eliminar el agente");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta); // 500 Error interno
        }
    }
}

