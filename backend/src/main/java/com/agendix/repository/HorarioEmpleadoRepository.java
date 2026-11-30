package com.agendix.repository;

import com.agendix.entity.HorarioEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HorarioEmpleadoRepository extends JpaRepository<HorarioEmpleado, Long> {

    Optional<HorarioEmpleado> findByEmpleadoIdAndDiaSemana(Long empleadoId, Byte diaSemana);

    Optional<HorarioEmpleado> findByIdAndEmpleadoNegocioId(Long horarioId, Long negocioId);

    java.util.List<HorarioEmpleado> findAllByEmpleadoIdOrderByDiaSemanaAsc(Long empleadoId);
}
