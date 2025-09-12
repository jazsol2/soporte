package com.soporte.respuesta.controller;

import com.soporte.respuesta.entity.Respuesta;
import com.soporte.respuesta.service.RespuestaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/respuestas")
public class RespuestaController {

    private final RespuestaService service;

    public RespuestaController(RespuestaService service) {
        this.service = service;
    }

    @GetMapping("/ticket/{idTicket}")
    public List<Respuesta> listarPorTicket(@PathVariable Long idTicket) {
        return service.listarPorTicket(idTicket);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Respuesta crear(@RequestBody Respuesta respuesta) {
        return service.crear(respuesta);
    }
}
