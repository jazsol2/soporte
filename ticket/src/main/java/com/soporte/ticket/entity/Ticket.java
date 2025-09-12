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

    private Long idCliente;  // viene del microservicio Clientes
    private Long idAgente;   // viene del microservicio Agentes

    @Enumerated(EnumType.STRING)
    private Categoria categoria;

    private String descripcion;

    @Enumerated(EnumType.STRING)
    private Prioridad prioridad;

    @Enumerated(EnumType.STRING)
    private Estado estado;

    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaActualizacion;

    // Enums
    public enum Categoria { FACTURACION, SOPORTE_TECNICO, RECLAMO, CONSULTA }
    public enum Prioridad { ALTA, MEDIA, BAJA }
    public enum Estado { PENDIENTE, EN_PROCESO, RESUELTO, CERRADO }
}
