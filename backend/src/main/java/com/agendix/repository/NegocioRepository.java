package com.agendix.repository;

import com.agendix.entity.Negocio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NegocioRepository extends JpaRepository<Negocio, Long> {

    List<Negocio> findAllByNombreIgnoreCase(String nombre);
}
