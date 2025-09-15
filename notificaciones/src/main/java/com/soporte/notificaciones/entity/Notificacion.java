package com.soporte.notificaciones.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion")
@Getter
@Setter
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")   // PK en la base
    private Long id;

    @Column(name = "destinatario", length = 50, nullable = false)
    private String destinatario;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private Estado estado;

    @Column(name = "fecha_envio", columnDefinition = "DATETIME(6)")
    private LocalDateTime fechaEnvio;

    @Column(name = "id_cliente")
    private Long idCliente;

    @Column(name = "id_ticket")
    private Long idTicket;

    @Column(name = "mensaje", length = 255)
    private String mensaje;

    @Column(name = "email_destinatario", length = 255)
    private String emailDestinatario;

    public enum Estado { ENVIADO, LEIDO }
}
