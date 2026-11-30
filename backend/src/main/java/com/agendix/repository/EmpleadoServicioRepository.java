package com.agendix.repository;

import com.agendix.entity.EmpleadoServicio;
import com.agendix.entity.EmpleadoServicioId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpleadoServicioRepository extends JpaRepository<EmpleadoServicio, EmpleadoServicioId> {

    boolean existsByIdEmpleadoIdAndIdServicioId(Long empleadoId, Long servicioId);

    boolean existsByIdEmpleadoIdAndServicioNegocioId(Long empleadoId, Long negocioId);
}
