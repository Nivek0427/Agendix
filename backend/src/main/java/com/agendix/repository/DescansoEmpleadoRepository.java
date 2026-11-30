package com.agendix.repository;

import com.agendix.entity.DescansoEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DescansoEmpleadoRepository extends JpaRepository<DescansoEmpleado, Long> {

    List<DescansoEmpleado> findAllByHorarioEmpleadoIdOrderByHoraInicioAsc(Long horarioEmpleadoId);

    Optional<DescansoEmpleado> findByIdAndHorarioEmpleadoEmpleadoNegocioId(Long descansoId, Long negocioId);
}
