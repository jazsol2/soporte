package com.soporte.notificaciones.repository;

import com.soporte.notificaciones.entity.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacionesRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByIdTicket(Long idTicket);
    List<Notificacion> findByIdCliente(Long idCliente);
}
