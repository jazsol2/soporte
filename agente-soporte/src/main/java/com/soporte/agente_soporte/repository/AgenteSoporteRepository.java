package com.soporte.agente_soporte.repository;

import com.soporte.agente_soporte.entity.AgenteSoporte;
import jakarta.validation.constraints.Email;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AgenteSoporteRepository extends JpaRepository<AgenteSoporte, Long> {
    List<AgenteSoporte> findByEstado(AgenteSoporte.Estado estado);

    boolean existsByEmail(@Email String email);
}
