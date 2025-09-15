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

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "id_cliente")
    private Long idCliente;

    @Enumerated(EnumType.STRING)
    private Estado estado; // sí conservamos el enum para el estado

    // Datos del agente (solo campos, porque es microservicio)
    @Column(name = "id_agente")
    private Long idAgente;

    @Transient
    private String agenteNombre;

    @Column(name = "email_cliente")
    private String emailCliente;

    // Enum para controlar estado del ticket
    public enum Estado {
        RESUELTO,
        EN_PROCESO,
        CERRADO,
        PENDIENTE
    }

    @PrePersist
    protected void prePersist() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void preUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
}

