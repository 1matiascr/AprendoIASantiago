package com.aprendoia.ms_jugadores.repository;

import com.aprendoia.ms_jugadores.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Integer> {
}