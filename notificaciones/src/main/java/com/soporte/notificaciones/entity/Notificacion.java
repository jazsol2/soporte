package com.soporte.notificaciones.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name="notificacion")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNotificacion;

    private Long idTicket;     // referencia al ticket
    private Long idCliente;    // referencia al cliente

    @Enumerated(EnumType.STRING)
    private Destinatario destinatario;  // CLIENTE o AGENTE

    @Column(nullable=false)
    private String emailDestinatario;   // correo real

    @Column(nullable=false)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.ENVIADO;

    @Column(nullable=false, updatable = false)
    private LocalDateTime fechaEnvio = LocalDateTime.now();

    public enum Destinatario { CLIENTE, AGENTE }
    public enum Estado { ENVIADO, FALLIDO, LEIDO }
    }

