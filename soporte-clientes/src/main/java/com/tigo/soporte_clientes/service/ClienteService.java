package com.tigo.soporte_clientes.service;

import com.tigo.soporte_clientes.entity.Cliente;
import com.tigo.soporte_clientes.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    // Listar solo clientes activos
    public List<Cliente> listarActivos() {
        return repository.findByEstado(Cliente.Estado.ACTIVO);
    }

    // Obtener cliente solo si está ACTIVO
    public Cliente obtenerActivoPorId(Long id) {
        Cliente cliente = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        if (cliente.getEstado() != Cliente.Estado.ACTIVO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cliente inactivo");
        }

        return cliente;
    }


    // Obtener cliente por número de documento (solo activos)
    public Optional<Cliente> obtenerPorDocumento(String documento) {
        return repository.findByNumDocumento(documento)
                .filter(cliente -> cliente.getEstado() == Cliente.Estado.ACTIVO);
    }

    // Crear cliente (siempre en estado ACTIVO)
    public Cliente crear(Cliente cliente) {
        cliente.setEstado(Cliente.Estado.ACTIVO);
        cliente.setCreatedAt(LocalDateTime.now());
        cliente.setDeletedAt(null);
        return repository.save(cliente);
    }

    // Actualizar cliente (NO permite cambiar el estado desde aquí)
    public Cliente actualizar(Long id, Cliente cliente) {
        Cliente existente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // Se mantienen estado y fechas originales
        cliente.setIdCliente(id);
        cliente.setEstado(existente.getEstado());
        cliente.setCreatedAt(existente.getCreatedAt());
        cliente.setDeletedAt(existente.getDeletedAt());

        return repository.save(cliente);
    }

    // Cambiar estado manualmente (ACTIVO / INACTIVO)
    public Cliente actualizarEstado(Long id, Cliente.Estado nuevoEstado) {
        Cliente cliente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        cliente.setEstado(nuevoEstado);

        if (nuevoEstado == Cliente.Estado.INACTIVO) {
            cliente.setDeletedAt(LocalDateTime.now());
        } else {
            cliente.setDeletedAt(null);
        }

        return repository.save(cliente);
    }
}

