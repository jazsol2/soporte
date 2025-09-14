package com.soporte.agente_soporte.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "agente_soporte")
@Getter
@Setter
public class AgenteSoporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgente;

    @Column(nullable = false, length = 100)
    @jakarta.validation.constraints.NotBlank
    private String nombre;

    @Column(nullable = false, length = 100)
    @jakarta.validation.constraints.NotBlank
    private String apellido;

    @Column(nullable = false, unique = true)
    @jakarta.validation.constraints.Email
    private String email;

    @Column(length = 15)
    private String telefono;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    private Estado estado=Estado.ACTIVO;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    public enum Rol {
        AGENTE_SOPORTE,      // atiende tickets de SOPORTE_TECNICO
        AGENTE_FACTURACION,   // atiende tickets de FACTURACION
        AGENTE_CONSULTA,      // atiende tickets de CONSULTA
        AGENTE_RECLAMO,       // atiende tickets de RECLAMO
        SUPERVISOR,
        ADMINISTRADOR
    }
    public enum Estado { ACTIVO, INACTIVO }
}

