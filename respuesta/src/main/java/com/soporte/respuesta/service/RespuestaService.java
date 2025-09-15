package com.soporte.respuesta.service;

import com.soporte.respuesta.entity.Respuesta;
import com.soporte.respuesta.repository.RespuestaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RespuestaService {

    private final RespuestaRepository respuestaRepository;

    public RespuestaService(RespuestaRepository respuestaRepository) {
        this.respuestaRepository = respuestaRepository;
    }

    public List<Respuesta> obtenerPorTicketId(Long idTicket) {
        return respuestaRepository.findByIdTicket(idTicket);
    }

    public Respuesta crearRespuesta(Respuesta respuesta, Long idAgente, String agenteNombre) {
        respuesta.setFechaCreacion(LocalDateTime.now());
        respuesta.setEstado(Respuesta.Estado.ENVIADA);

        if (idAgente != null) respuesta.setIdAgente(idAgente);
        if (agenteNombre != null) respuesta.setAgenteNombre(agenteNombre);

        return respuestaRepository.save(respuesta);
    }


    public Respuesta actualizarRespuesta(Respuesta respuesta) {
        return respuestaRepository.save(respuesta);
    }

    public void eliminarRespuesta(Long id) {
        respuestaRepository.deleteById(id);
    }

}
