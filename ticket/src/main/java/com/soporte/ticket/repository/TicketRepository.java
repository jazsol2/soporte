package com.soporte.ticket.repository;

import com.soporte.ticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Devuelve todos los tickets que estén en un estado específico (enum)
    List<Ticket> findByEstado(Ticket.Estado estado);

}
