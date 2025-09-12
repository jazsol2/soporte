package com.soporte.ticket.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class ClienteDTO {
    // Getters y setters
    private Long idCliente;
    private String nombre;
    private String apellido;
    private String tipoDocumento;
    private String numDocumento;
    private String email;
    private String telefono;
    private String direccion;
    private String estado;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

}
