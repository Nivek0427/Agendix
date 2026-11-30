package com.agendix.repository;

import com.agendix.entity.HorarioNegocio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface HorarioNegocioRepository extends JpaRepository<HorarioNegocio, Long> {

    Optional<HorarioNegocio> findByNegocioIdAndDiaSemana(Long negocioId, Byte diaSemana);

    List<HorarioNegocio> findAllByNegocioIdOrderByDiaSemanaAsc(Long negocioId);
}
