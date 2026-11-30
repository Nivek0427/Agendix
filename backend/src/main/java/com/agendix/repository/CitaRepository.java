package com.agendix.repository;

import com.agendix.entity.Cita;
import com.agendix.enums.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    Optional<Cita> findByIdAndNegocioId(Long citaId, Long negocioId);

    List<Cita> findAllByNegocioIdAndInicioBetweenOrderByInicioAsc(Long negocioId,
                                                                    LocalDateTime desde,
                                                                    LocalDateTime hasta);

    List<Cita> findAllByNegocioIdAndEstadoAndInicioBetweenOrderByInicioAsc(Long negocioId,
                                                                            EstadoCita estado,
                                                                            LocalDateTime desde,
                                                                            LocalDateTime hasta);

    List<Cita> findAllByNegocioIdAndEmpleadoIdAndEstadoInAndInicioBetweenOrderByInicioAsc(
            Long negocioId, Long empleadoId, Collection<EstadoCita> estados,
            LocalDateTime desde, LocalDateTime hasta);

    List<Cita> findAllByNegocioIdAndEmpleadoIdAndEstadoInAndInicioBetween(
            Long negocioId, Long empleadoId, Collection<EstadoCita> estados,
            LocalDateTime desde, LocalDateTime hasta);

    @Query("""
            select c from Cita c
            where c.negocio.id = :negocioId
              and c.empleado.id = :empleadoId
              and c.estado in :estados
              and c.inicio < :finSolicitado
              and c.fin > :inicioSolicitado
            order by c.inicio asc
            """)
    List<Cita> findSuperposiciones(@Param("negocioId") Long negocioId,
                                   @Param("empleadoId") Long empleadoId,
                                   @Param("estados") Collection<EstadoCita> estados,
                                   @Param("inicioSolicitado") LocalDateTime inicioSolicitado,
                                   @Param("finSolicitado") LocalDateTime finSolicitado);

    @Query("""
            select c from Cita c
            where c.id <> :citaId
              and c.negocio.id = :negocioId
              and c.empleado.id = :empleadoId
              and c.estado in :estados
              and c.inicio < :finSolicitado
              and c.fin > :inicioSolicitado
            order by c.inicio asc
            """)
    List<Cita> findSuperposicionesExcluyendoCita(@Param("citaId") Long citaId,
                                                 @Param("negocioId") Long negocioId,
                                                 @Param("empleadoId") Long empleadoId,
                                                 @Param("estados") Collection<EstadoCita> estados,
                                                 @Param("inicioSolicitado") LocalDateTime inicioSolicitado,
                                                 @Param("finSolicitado") LocalDateTime finSolicitado);
}
