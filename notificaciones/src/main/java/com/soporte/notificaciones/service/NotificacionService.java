package com.soporte.notificaciones.service;

import com.soporte.notificaciones.entity.Notificacion;
import com.soporte.notificaciones.repository.NotificacionesRepository;
import ec.ms.correo.msEmail.service.model.EmailDTO;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionesRepository repository;
    @Getter
    private final RestTemplate restTemplate;

    public NotificacionService(NotificacionesRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    // Listar todas
    public List<Notificacion> listarTodas() {
        return repository.findAll();
    }

    // Listar por ticket
    public List<Notificacion> listarPorTicket(Long idTicket) {
        return repository.findByIdTicket(idTicket);
    }

    // Listar por cliente
    public List<Notificacion> listarPorCliente(Long idCliente) {
        return repository.findByIdCliente(idCliente);
    }

    // Crear notificación
    public Notificacion crear(Notificacion notificacion) {
        EmailDTO email = new EmailDTO();

        // Usar el destinatario que venga en la entidad Notificacion
        email.setDestinatario(notificacion.getEmailDestinatario());
        email.setAsunto("Nueva notificación de soporte");
        email.setMensaje(notificacion.getMensaje());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    "http://localhost:8093/send-email",
                    email,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                notificacion.setEstado(Notificacion.Estado.ENVIADO);
            } else {
                notificacion.setEstado(Notificacion.Estado.FALLIDO);
            }
        } catch (Exception e) {
            notificacion.setEstado(Notificacion.Estado.FALLIDO);
            System.err.println("Error enviando correo: " + e.getMessage());
        }

        return repository.save(notificacion);
    }

    // Obtener por ID
    public Notificacion obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));
    }

    // Actualizar mensaje y destinatario
    public Notificacion actualizar(Long id, Notificacion notificacion) {
        Notificacion existente = obtenerPorId(id);
        existente.setMensaje(notificacion.getMensaje());
        existente.setDestinatario(notificacion.getDestinatario());
        return repository.save(existente);
    }

    // Cambiar estado (ENVIADO / LEIDO / FALLIDO)
    public Notificacion cambiarEstado(Long id, Notificacion.Estado estado) {
        Notificacion existente = obtenerPorId(id);
        existente.setEstado(estado);
        return repository.save(existente);
    }

    // Eliminación física
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
