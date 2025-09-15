package com.soporte.ticket.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket")
@Getter
@Setter
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTicket;

    private String descripcion;

    private String categoria; // simplemente String, no enum

    private String prioridad;

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private Long idCliente;

    @Enumerated(EnumType.STRING)
    private Estado estado; // sí conservamos el enum para el estado

    // Datos del agente (solo campos, porque es microservicio)
    @Transient
    private Long agenteId;

    @Transient
    private String agenteNombre;

    // Enum para controlar estado del ticket
    public enum Estado {
        RESUELTO,
        EN_PROCESO,
        CERRADO,
        PENDIENTE
    }
}

