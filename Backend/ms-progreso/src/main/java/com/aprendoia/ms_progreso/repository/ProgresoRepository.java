package com.aprendoia.ms_progreso.repository;

import com.aprendoia.ms_progreso.model.Progreso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProgresoRepository extends JpaRepository<Progreso, Integer> {
    List<Progreso> findByPlayerId(Integer playerId);
}