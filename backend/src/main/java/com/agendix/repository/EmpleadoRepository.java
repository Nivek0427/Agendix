package com.agendix.repository;

import com.agendix.entity.Empleado;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    List<Empleado> findAllByNegocioIdAndActivoTrueOrderByNombreAsc(Long negocioId);

    List<Empleado> findAllByNegocioIdOrderByNombreAsc(Long negocioId);

    Optional<Empleado> findByIdAndNegocioId(Long empleadoId, Long negocioId);

    Optional<Empleado> findByUsuarioIdAndNegocioId(Long usuarioId, Long negocioId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select e from Empleado e
            where e.id = :empleadoId and e.negocio.id = :negocioId
            """)
    Optional<Empleado> findByIdAndNegocioIdForUpdate(@Param("empleadoId") Long empleadoId,
                                                      @Param("negocioId") Long negocioId);
}
