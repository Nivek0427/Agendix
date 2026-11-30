package com.agendix.repository;

import com.agendix.entity.BloqueoDisponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BloqueoDisponibilidadRepository extends JpaRepository<BloqueoDisponibilidad, Long> {

    List<BloqueoDisponibilidad> findAllByEmpleadoIdAndEmpleadoNegocioIdAndInicioLessThanAndFinGreaterThan(
            Long empleadoId, Long negocioId, LocalDateTime finSolicitado, LocalDateTime inicioSolicitado);

    List<BloqueoDisponibilidad> findAllByEmpleadoIdAndEmpleadoNegocioIdOrderByInicioAsc(Long empleadoId, Long negocioId);

    Optional<BloqueoDisponibilidad> findByIdAndEmpleadoNegocioId(Long bloqueoId, Long negocioId);
}
