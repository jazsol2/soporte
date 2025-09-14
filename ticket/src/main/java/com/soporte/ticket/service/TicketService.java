package com.soporte.ticket.service;

import com.tigo.soporte_clientes.entity.Cliente;
import com.soporte.ticket.entity.Ticket;
import com.soporte.ticket.repository.TicketRepository;
import ec.ms.correo.msEmail.service.IEmailService;
import ec.ms.correo.msEmail.service.model.EmailDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repository;
    private final IEmailService emailService;

    private static final long MINUTOS_NOTIFICACION = 10;
    private static final long MINUTOS_CIERRE = 30;

    @Autowired
    private RestTemplate restTemplate;

    public TicketService(TicketRepository repository, IEmailService emailService) {
        this.repository = repository;
        this.emailService = emailService;
    }

    // -----------------------
    // Scheduler para tickets pendientes
    // -----------------------
    @Scheduled(fixedRate = 300000) // cada 5 minutos
    public void revisarTicketsPendientesScheduler() {
        try {
            List<Ticket> pendientes = repository.findByEstado(Ticket.Estado.PENDIENTE);
            LocalDateTime ahora = LocalDateTime.now();

            for (Ticket t : pendientes) {
                long minutos = Duration.between(t.getFechaCreacion(), ahora).toMinutes();

                if (minutos >= MINUTOS_NOTIFICACION && minutos < MINUTOS_CIERRE) {
                    Cliente cliente = obtenerCliente(t.getIdCliente());
                    if (cliente != null) {
                        enviarNotificacion(cliente.getEmail(), "Recordatorio Ticket Pendiente",
                                "Tu ticket con ID " + t.getIdTicket() + " sigue pendiente de asignación.");
                    }
                } else if (minutos >= MINUTOS_CIERRE) {
                    t.setEstado(Ticket.Estado.CERRADO);
                    t.setFechaActualizacion(LocalDateTime.now());
                    repository.save(t);

                    Cliente cliente = obtenerCliente(t.getIdCliente());
                    if (cliente != null) {
                        enviarNotificacion(cliente.getEmail(), "Ticket Cerrado Automáticamente",
                                "Tu ticket con ID " + t.getIdTicket() + " se cerró automáticamente por falta de respuesta.");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error en scheduler de tickets: " + e.getMessage());
        }
    }

    // -----------------------
    // CRUD y lógica de tickets
    // -----------------------
    public List<Ticket> listar() {
        return repository.findAll();
    }

    public Ticket obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado con ID: " + id));
    }

    public Ticket crear(Ticket ticket) {
        System.out.println("🚀 Iniciando creación de ticket para cliente: " + ticket.getIdCliente());

        // Verificar que el cliente existe y está activo
        Cliente cliente = obtenerCliente(ticket.getIdCliente());
        if (cliente == null) {
            throw new RuntimeException("El cliente con ID " + ticket.getIdCliente() + " no existe en el sistema.");
        }
        if (!"ACTIVO".equalsIgnoreCase(cliente.getEstado().name())) {
            throw new RuntimeException("El cliente no está activo en el sistema.");
        }

        // Validación: no duplicar ticket pendiente o en proceso para la misma categoría
        List<Ticket.Estado> estadosValidos = Arrays.asList(Ticket.Estado.PENDIENTE, Ticket.Estado.EN_PROCESO);
        List<Ticket> existentes = repository.findByIdClienteAndCategoriaAndEstadoIn(
                ticket.getIdCliente(),
                ticket.getCategoria(),
                estadosValidos
        );

        if (!existentes.isEmpty()) {
            throw new RuntimeException("Ya existe un ticket pendiente o en proceso para esta categoría.");
        }

        // Configurar ticket
        ticket.setEstado(Ticket.Estado.PENDIENTE);
        ticket.setIdAgente(null);
        ticket.setFechaCreacion(LocalDateTime.now());
        ticket.setFechaActualizacion(LocalDateTime.now());

        Ticket creado = repository.save(ticket);
        System.out.println("✅ Ticket creado con ID: " + creado.getIdTicket());

        // Enviar notificación al cliente usando microservicio de email
        enviarNotificacion(cliente.getEmail(),
                "Nuevo ticket creado",
                "Tu ticket con ID " + creado.getIdTicket() + " ha sido creado y está pendiente de asignación.");

        return creado;
    }

    public Ticket asignarAgente(Long idTicket, Long idAgente) {
        Ticket ticket = obtenerPorId(idTicket);
        if (ticket.getEstado() != Ticket.Estado.PENDIENTE) {
            throw new RuntimeException("Solo se pueden asignar tickets pendientes. Estado actual: " + ticket.getEstado());
        }

        ticket.setIdAgente(idAgente);
        ticket.setEstado(Ticket.Estado.EN_PROCESO);
        ticket.setFechaActualizacion(LocalDateTime.now());
        Ticket actualizado = repository.save(ticket);

        // Notificación al cliente por email
        Cliente cliente = obtenerCliente(ticket.getIdCliente());
        if (cliente != null) {
            enviarNotificacion(cliente.getEmail(),
                    "Ticket en proceso",
                    "Tu ticket con ID " + actualizado.getIdTicket() + " ahora está en proceso y asignado a un agente.");
        }

        return actualizado;
    }

    public Ticket actualizar(Long id, Ticket t) {
        Ticket existente = obtenerPorId(id);

        existente.setCategoria(t.getCategoria());
        existente.setDescripcion(t.getDescripcion());
        existente.setPrioridad(t.getPrioridad());
        existente.setEstado(t.getEstado());
        existente.setFechaActualizacion(LocalDateTime.now());

        Ticket actualizado = repository.save(existente);

        // Opcional: enviar notificación si cambia estado
        if (t.getEstado() == Ticket.Estado.CERRADO) {
            Cliente cliente = obtenerCliente(existente.getIdCliente());
            if (cliente != null) {
                enviarNotificacion(cliente.getEmail(),
                        "Ticket Cerrado",
                        "Tu ticket con ID " + actualizado.getIdTicket() + " ha sido cerrado.");
            }
        }

        return actualizado;
    }

    public boolean eliminar(Long id) {
        Ticket existente = repository.findById(id).orElse(null);
        if (existente == null) return false;
        repository.delete(existente);
        return true;
    }

    // -----------------------
    // Métodos auxiliares - LLAMADAS DIRECTAS
    // -----------------------

    // Método para obtener información de cliente desde microservicio clientes
    private Cliente obtenerCliente(Long idCliente) {
        try {
            String url = "http://localhost:8082/clientes/" + idCliente;
            System.out.println("📞 Llamando a servicio clientes: " + url);

            Cliente cliente = restTemplate.getForObject(url, Cliente.class);
            System.out.println("✅ Cliente obtenido: " + (cliente != null ? cliente.getEmail() : "null"));

            return cliente;
        } catch (HttpClientErrorException e) {
            System.err.println("⚠️ Error HTTP al consultar cliente: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            return null;
        } catch (RestClientException e) {
            System.err.println("⚠️ Error de conexión al consultar cliente: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("⚠️ Error inesperado al consultar cliente: " + e.getMessage());
            return null;
        }
    }

    // Método de envío de email
    private void enviarNotificacion(String destinatario, String asunto, String mensaje) {
        try {
            EmailDTO email = new EmailDTO();
            email.setDestinatario(destinatario);
            email.setAsunto(asunto);
            email.setMensaje(mensaje);

            emailService.sendMail(email);
            System.out.println("📧 Email enviado a: " + destinatario);
        } catch (Exception e) {
            System.err.println("⚠️ Error al enviar email a " + destinatario + ": " + e.getMessage());
        }
    }
}