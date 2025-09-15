package com.soporte.respuesta.repository;

import com.soporte.respuesta.entity.Respuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {

    // Buscar respuestas por ticketId
    List<Respuesta> findByTicketId(Long ticketId);

    List<Respuesta> findByEstado(Respuesta.Estado estado);

    List<Respuesta> findByAgenteId(Long agenteId);
}

