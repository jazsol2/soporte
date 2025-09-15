package com.soporte.respuesta.controller;

import com.soporte.respuesta.entity.Respuesta;
import com.soporte.respuesta.service.RespuestaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/respuestas")
public class RespuestaController {

    private final RespuestaService respuestaService;

    public RespuestaController(RespuestaService respuestaService) {
        this.respuestaService = respuestaService;
    }

    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<Respuesta>> obtenerPorTicket(@PathVariable Long ticketId) {
        List<Respuesta> respuestas = respuestaService.obtenerPorTicketId(ticketId);
        return ResponseEntity.ok(respuestas);
    }

    @PostMapping
    public ResponseEntity<Respuesta> crearRespuesta(@RequestBody Respuesta respuesta) {
        Respuesta nuevaRespuesta = respuestaService.crearRespuesta(respuesta);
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
