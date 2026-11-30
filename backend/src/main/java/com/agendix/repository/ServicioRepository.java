package com.agendix.repository;

import com.agendix.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    List<Servicio> findAllByNegocioIdAndActivoTrueOrderByNombreAsc(Long negocioId);

    List<Servicio> findAllByNegocioIdOrderByNombreAsc(Long negocioId);

    Optional<Servicio> findByIdAndNegocioId(Long servicioId, Long negocioId);
}
