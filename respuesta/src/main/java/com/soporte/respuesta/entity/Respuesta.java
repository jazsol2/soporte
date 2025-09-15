package com.soporte.respuesta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "respuesta")
@Getter
@Setter
public class Respuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_respuesta") // ⚡ aquí debería llamarse igual que en tu BD
    private Long id;

    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    @Column(nullable = false, length = 255) // varchar(255) en BD
    private String mensaje;

    @Column(name = "fecha_creacion", columnDefinition = "DATETIME(6)")
    private LocalDateTime fechaCreacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    @Column(name = "agente_id")
    private Long agenteId;

    @Column(name = "agente_nombre", length = 100)
    private String agenteNombre;

    public enum Estado {
        ENVIADA,
        LEIDA
    }
}
