package com.tigo.soporte_clientes.repository;

import com.tigo.soporte_clientes.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByNumDocumento(String numDocumento);

    List<Cliente> findByEstado(Cliente.Estado estado);
}
