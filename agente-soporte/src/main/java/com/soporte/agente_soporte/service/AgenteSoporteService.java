package com.soporte.agente_soporte.service;

import com.soporte.agente_soporte.entity.AgenteSoporte;
import com.soporte.agente_soporte.repository.AgenteSoporteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgenteSoporteService {

    @Autowired
    private AgenteSoporteRepository repository;

    public AgenteSoporteService(AgenteSoporteRepository repository) {
        this.repository = repository;
    }

    // Listar solo activos
    public List<AgenteSoporte> listarActivos() {
        return repository.findByEstado(AgenteSoporte.Estado.ACTIVO);
    }

    // Obtener por ID
    public AgenteSoporte obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agente no encontrado"));
    }

    // Crear nuevo agente
    public AgenteSoporte crear(AgenteSoporte agente) {
        if (repository.existsByEmail(agente.getEmail())) {
            throw new IllegalArgumentException("El agente con este email ya existe");
        }

        // Validar rol
        if (agente.getRol() == null) {
            throw new IllegalArgumentException("El campo 'rol' es obligatorio. Valores permitidos: [AGENTE, SUPERVISOR, ADMINISTRADOR]");
        }

        // Validar estado
        if (agente.getEstado() == null) {
            agente.setEstado(AgenteSoporte.Estado.ACTIVO); // valor por defecto
        }

        return repository.save(agente);
    }

    // Actualizar agente
    public AgenteSoporte actualizar(Long id, AgenteSoporte datos) {
        AgenteSoporte existente = obtenerPorId(id);

        existente.setNombre(datos.getNombre());
        existente.setApellido(datos.getApellido());
        existente.setTelefono(datos.getTelefono());

        // Solo actualizar email si no se repite en otro agente
        if (datos.getEmail() != null && !datos.getEmail().equals(existente.getEmail())) {
            if (repository.existsByEmail(datos.getEmail())) {
                throw new IllegalArgumentException("Otro agente ya tiene este email");
            }
            existente.setEmail(datos.getEmail());
        }

        // Validar rol
        if (datos.getRol() == null) {
            throw new IllegalArgumentException("El rol es obligatorio (AGENTE, SUPERVISOR o ADMINISTRADOR)");
        }
        existente.setRol(datos.getRol());


        return repository.save(existente);
    }

    // Cambiar estado (ACTIVO / INACTIVO)
    public void cambiarEstado(Long id, AgenteSoporte.Estado estado) {
        AgenteSoporte agente = obtenerPorId(id);

        if (estado != AgenteSoporte.Estado.ACTIVO && estado != AgenteSoporte.Estado.INACTIVO) {
            throw new IllegalArgumentException("Estado inválido: " + estado);
        }

        agente.setEstado(estado);
        repository.save(agente);
    }

    // Soft delete (desactivar)
    public void eliminar(Long id) {
        AgenteSoporte agente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El agente con id " + id + " no existe"));
        agente.setEstado(AgenteSoporte.Estado.INACTIVO);
        repository.save(agente);
    }

}

