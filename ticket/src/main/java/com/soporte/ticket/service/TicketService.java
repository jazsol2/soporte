package com.soporte.ticket.service;

import com.soporte.ticket.entity.Ticket;
import com.soporte.ticket.entity.AgenteDTO;
import com.soporte.ticket.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repository;
    private final RestTemplate restTemplate;

    public TicketService(TicketRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    // Crear un ticket
    public Ticket crearTicket(Ticket ticket) {
        return repository.save(ticket);
    }

    // Listar todos los tickets
    public List<Ticket> listarTickets() {
        return repository.findAll();
    }

    // Listar tickets por estado (enum)
    public List<Ticket> listarTicketsPorEstado(Ticket.Estado estado) {
        return repository.findByEstado(estado);
    }

    // Obtener ticket por ID
    public Ticket obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
    }

    // Actualizar un ticket (solo campos editables)
    public Ticket actualizarTicket(Long id, Ticket t) {
        Ticket existente = obtenerPorId(id);
        existente.setDescripcion(t.getDescripcion());
        existente.setCategoria(t.getCategoria());
        existente.setPrioridad(t.getPrioridad());
        existente.setEstado(t.getEstado());
        return repository.save(existente);
    }

    // Asignar agente a un ticket
    public Ticket asignarAgente(Long ticketId, Long agenteId) {
        Ticket ticket = obtenerPorId(ticketId);

        // Llamada al microservicio de agentes
        String url = "http://localhost:8080/agentes/" + agenteId;
        AgenteDTO agente = restTemplate.getForObject(url, AgenteDTO.class);

        if (agente != null) {
            ticket.setAgenteId(agente.getIdAgente());
            ticket.setAgenteNombre(agente.getNombre() + " " + agente.getApellido());
        } else {
            throw new RuntimeException("Agente no encontrado con ID: " + agenteId);
        }

        return repository.save(ticket);
    }
}

