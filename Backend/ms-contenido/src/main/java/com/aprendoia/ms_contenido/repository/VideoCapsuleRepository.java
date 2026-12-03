package com.aprendoia.ms_contenido.repository;

import com.aprendoia.ms_contenido.model.VideoCapsule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VideoCapsuleRepository extends JpaRepository<VideoCapsule, Integer> {
    List<VideoCapsule> findByPointId(int pointId);
}