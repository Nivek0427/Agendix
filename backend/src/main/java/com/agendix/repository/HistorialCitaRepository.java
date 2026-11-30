package com.agendix.repository;

import com.agendix.entity.HistorialCita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialCitaRepository extends JpaRepository<HistorialCita, Long> {

    List<HistorialCita> findAllByCitaIdOrderByCreatedAtDesc(Long citaId);
}
