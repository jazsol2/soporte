package com.soporte.ticket.service;

import com.soporte.ticket.entity.Ticket;
import com.soporte.ticket.entity.ClienteDTO;
import com.soporte.ticket.entity.AgenteDTO;
import com.soporte.ticket.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repository;
    private final RestTemplate restTemplate;

    public TicketService(TicketRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    // --- Crear un ticket ---
    public Ticket crearTicket(Ticket ticket) {
        ticket.setEstado(Ticket.Estado.PENDIENTE);
        ticket.setFechaActualizacion(LocalDateTime.now());

        Ticket guardado = repository.save(ticket);

        // Completar info de agente y cliente
        asignarDatosAgente(guardado);
        asignarDatosCliente(guardado);

        return guardado;
    }

    // --- Listar todos los tickets ---
    public List<Ticket> listarTickets() {
        List<Ticket> tickets = repository.findAll();
        tickets.forEach(ticket -> {
            asignarDatosAgente(ticket);
            asignarDatosCliente(ticket);
        });
        return tickets;
    }

    // --- Listar tickets por estado ---
    public List<Ticket> listarTicketsPorEstado(Ticket.Estado estado) {
        List<Ticket> tickets = repository.findByEstado(estado);
        tickets.forEach(ticket -> {
            asignarDatosAgente(ticket);
            asignarDatosCliente(ticket);
        });
        return tickets;
    }

    // --- Obtener ticket por ID ---
    public Ticket obtenerPorId(Long id) {
        Ticket ticket = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        asignarDatosAgente(ticket);
        asignarDatosCliente(ticket);
        return ticket;
    }

    // --- Actualizar ticket ---
    public Ticket actualizar(Ticket t) {
        if (t.getIdTicket() == null) {
            throw new IllegalArgumentException("El ticket debe tener un ID válido para actualizar");
        }

        Ticket existente = obtenerPorId(t.getIdTicket());
        existente.setDescripcion(t.getDescripcion());
        existente.setCategoria(t.getCategoria());
        existente.setPrioridad(t.getPrioridad());
        existente.setEstado(t.getEstado());
        existente.setIdAgente(t.getIdAgente());
        existente.setFechaActualizacion(LocalDateTime.now());

        asignarDatosAgente(existente);
        asignarDatosCliente(existente);

        return repository.save(existente);
    }

    // --- Asignar agente a un ticket ---
    public Ticket asignarAgente(Long idTicket, Long idAgente) {
        Ticket ticket = obtenerPorId(idTicket);
        ticket.setIdAgente(idAgente);
        ticket.setEstado(Ticket.Estado.EN_PROCESO);
        ticket.setFechaActualizacion(LocalDateTime.now());

        asignarDatosAgente(ticket);
        asignarDatosCliente(ticket);

        return repository.save(ticket);
    }

    // --- Cerrar ticket ---
    public Ticket cerrarTicket(Long idTicket) {
        Ticket ticket = obtenerPorId(idTicket);
        ticket.setEstado(Ticket.Estado.CERRADO);
        ticket.setFechaActualizacion(LocalDateTime.now());

        asignarDatosAgente(ticket);
        asignarDatosCliente(ticket);

        return repository.save(ticket);
    }

    // --- Resolver ticket ---
    public Ticket resolverTicket(Long idTicket) {
        Ticket ticket = obtenerPorId(idTicket);
        ticket.setEstado(Ticket.Estado.RESUELTO);
        ticket.setFechaActualizacion(LocalDateTime.now());

        asignarDatosAgente(ticket);
        asignarDatosCliente(ticket);

        return repository.save(ticket);
    }

    // --- Método privado para llenar datos del agente ---
    private void asignarDatosAgente(Ticket ticket) {
        if (ticket.getIdAgente() != null) {
            try {
                String url = "http://localhost:8080/agentes/" + ticket.getIdAgente();
                AgenteDTO agente = restTemplate.getForObject(url, AgenteDTO.class);
                if (agente != null) {
                    ticket.setAgenteNombre(agente.getNombre() + " " + agente.getApellido());
                } else {
                    ticket.setIdAgente(null);
                    ticket.setAgenteNombre(null);
                }
            } catch (Exception e) {
                ticket.setAgenteNombre(null);
            }
        }
    }

    // --- Método privado para llenar email del cliente ---
    private void asignarDatosCliente(Ticket ticket) {
        if (ticket.getIdCliente() != null) {
            try {
                String url = "http://localhost:8082/clientes/" + ticket.getIdCliente();
                ClienteDTO cliente = restTemplate.getForObject(url, ClienteDTO.class);
                if (cliente != null) {
                    ticket.setEmailCliente(cliente.getEmail());
                } else {
                    ticket.setEmailCliente(null);
                }
            } catch (Exception e) {
                ticket.setEmailCliente(null);
            }
        }
    }
}

