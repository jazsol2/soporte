package com.soporte.respuesta.repository;

import com.soporte.respuesta.entity.Respuesta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
    List<Respuesta> findByIdTicket(Long idTicket);
}
