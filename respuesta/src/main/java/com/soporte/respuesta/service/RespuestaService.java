package com.soporte.respuesta.service;

import com.soporte.respuesta.entity.Respuesta;
import com.soporte.respuesta.repository.RespuestaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RespuestaService {

    private static final Logger logger = LoggerFactory.getLogger(RespuestaService.class);

    private final RespuestaRepository repository;
    private final RestTemplate restTemplate;

    public RespuestaService(RespuestaRepository repository, @LoadBalanced RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    /**
     * Listar todas las respuestas asociadas a un ticket
     */
    public List<Respuesta> listarPorTicket(Long idTicket) {
        return repository.findByIdTicket(idTicket);
    }

    /**
     * Crear respuesta, registrar notificación y enviar email
     */
    public Respuesta crear(Respuesta respuesta) {
        respuesta.setFechaCreacion(LocalDateTime.now());
        Respuesta creada = repository.save(respuesta);

        Long idTicket = respuesta.getIdTicket();
        Long idCliente = null;
        String emailCliente = null;

        // Obtener información del ticket desde el microservicio TICKET
        try {
            Map<?, ?> ticketResp = restTemplate.getForObject("http://localhost:8083/tickets/" + idTicket, Map.class);
            if (ticketResp != null && ticketResp.get("idCliente") != null) {
                idCliente = toLong(ticketResp.get("idCliente"));
            }
        } catch (RestClientException e) {
            logger.error("No se pudo obtener el ticket {}: {}", idTicket, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }


        //Obtener email del cliente desde el microservicio CLIENTES
        if (idCliente != null) {
            try {
                Map<?, ?> clienteResp = restTemplate.getForObject("http://localhost:8082/clientes/" + idCliente, Map.class);
                if (clienteResp != null && clienteResp.get("email") != null) {
                    emailCliente = clienteResp.get("email").toString();
                }
            } catch (RestClientException e) {
                logger.error("No se pudo obtener el cliente {}: {}", idCliente, e.getMessage());
            }
        }


        //Registrar notificación en el microservicio NOTIFICACIONES
        if (idCliente != null) {
            try {
                Map<String, Object> notificacion = new HashMap<>();
                notificacion.put("idTicket", idTicket);
                notificacion.put("idCliente", idCliente);
                notificacion.put("mensaje", "Hay una nueva respuesta en el ticket #" + idTicket);
                notificacion.put("destinatario", "cliente");
                notificacion.put("estado", "ENVIADO");

                restTemplate.postForEntity("http://localhost:8081/notificaciones", notificacion, String.class);
            } catch (RestClientException e) {
                logger.error("Error al registrar notificación: {}", e.getMessage());
            }
        }


        // Enviar email al cliente desde el microservicio SEND-EMAIL
        if (emailCliente != null) {
            try {
                Map<String, String> email = new HashMap<>();
                email.put("destinatario", emailCliente);
                email.put("asunto", "Respuesta a tu ticket #" + idTicket);
                email.put("mensaje", respuesta.getMensaje());
                restTemplate.postForEntity("http://localhost:8093/send-email", email, String.class);
            } catch (RestClientException e) {
                logger.error("Error al enviar email al cliente {}: {}", idCliente, e.getMessage());
            }
        } else {
            logger.warn("No se encontró email del cliente {}, omitiendo envío de email.", idCliente);
        }

        return creada;
    }

    /**
     * Conversión segura a Long
     */
    private Long toLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).longValue();
        try {
            return Long.parseLong(obj.toString());
        } catch (NumberFormatException e) {
            logger.warn("Error al convertir a Long: {}", obj);
            return null;
        }
    }
}
