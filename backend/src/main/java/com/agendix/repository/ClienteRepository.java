package com.agendix.repository;

import com.agendix.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findAllByNegocioIdOrderByNombreAsc(Long negocioId);

    Optional<Cliente> findByIdAndNegocioId(Long clienteId, Long negocioId);

    Optional<Cliente> findByNegocioIdAndTelefono(Long negocioId, String telefono);

    boolean existsByNegocioIdAndTelefono(Long negocioId, String telefono);

    boolean existsByNegocioIdAndTelefonoAndIdNot(Long negocioId, String telefono, Long clienteId);
}
