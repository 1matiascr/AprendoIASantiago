package com.aprendoia.ms_jugadores.controller;

import com.aprendoia.ms_jugadores.model.Player;
import com.aprendoia.ms_jugadores.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    @Autowired
    private PlayerRepository repository;

    @GetMapping
    public List<Player> getPlayers() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Player> getPlayerById(@PathVariable Integer id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Player> createPlayer(@RequestBody Player player) {
        if (player.getId() != null && player.getId() == 0) {
            player.setId(null); // Permite que MySQL asigne autoincremento si Android envía id=0
        }
        return ResponseEntity.ok(repository.save(player));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Player> updatePlayer(@PathVariable Integer id, @RequestBody Player player) {
        return repository.findById(id).map(existing -> {
            existing.setName(player.getName());
            existing.setAlias(player.getAlias());
            existing.setAvatar(player.getAvatar());
            existing.setPoints(player.getPoints());
            existing.setQrCount(player.getQrCount());
            existing.setPass(player.getPass());
            existing.setAdmin(player.isAdmin());
            existing.setCreator(player.isCreator());
            return ResponseEntity.ok(repository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Endpoint interno llamado por ms-progreso vía OpenFeign
    @PutMapping("/{id}/sumar-progreso")
    public ResponseEntity<Player> sumarProgreso(@PathVariable Integer id, @RequestParam int puntos) {
        return repository.findById(id).map(existing -> {
            existing.setPoints(existing.getPoints() + puntos);
            existing.setQrCount(existing.getQrCount() + 1);
            return ResponseEntity.ok(repository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }
}