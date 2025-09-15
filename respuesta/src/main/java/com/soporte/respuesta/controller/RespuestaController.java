package com.soporte.respuesta.controller;

import com.soporte.respuesta.entity.Respuesta;
import com.soporte.respuesta.repository.RespuestaRepository;
import com.soporte.respuesta.service.RespuestaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/respuestas")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class RespuestaController {

    private final RespuestaService respuestaService;

    public RespuestaController(RespuestaService respuestaService) {
        this.respuestaService = respuestaService;
    }

    @GetMapping("/ticket/{idTicket}")
    public ResponseEntity<List<Respuesta>> obtenerPorTicket(@PathVariable Long idTicket) {
        List<Respuesta> respuestas = respuestaService.obtenerPorTicketId(idTicket);
        return ResponseEntity.ok(respuestas);
    }

    @PostMapping
    public ResponseEntity<Respuesta> crearRespuesta(@RequestBody Respuesta respuesta) {
        // Aquí asumimos que el frontend envía idAgente y agenteNombre
        Respuesta nuevaRespuesta = respuestaService.crearRespuesta(
                respuesta,
                respuesta.getIdAgente(),
                respuesta.getAgenteNombre()
        );
        return ResponseEntity.ok(nuevaRespuesta);
    }

    @PutMapping
    public ResponseEntity<Respuesta> actualizarRespuesta(@RequestBody Respuesta respuesta) {
        Respuesta respActualizada = respuestaService.actualizarRespuesta(respuesta);
        return ResponseEntity.ok(respActualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRespuesta(@PathVariable Long id) {
        respuestaService.eliminarRespuesta(id);
        return ResponseEntity.noContent().build();
    }
}
