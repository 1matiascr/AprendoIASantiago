package com.aprendoia.ms_progreso.controller;

import com.aprendoia.ms_progreso.client.ContenidoClient;
import com.aprendoia.ms_progreso.client.JugadorClient;
import com.aprendoia.ms_progreso.model.Progreso;
import com.aprendoia.ms_progreso.repository.ProgresoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/progress")
public class ProgresoController {

    @Autowired private ProgresoRepository repository;
    @Autowired private JugadorClient jugadorClient;
    @Autowired private ContenidoClient contenidoClient;

    @GetMapping
    public List<Progreso> getAllProgress() {
        return repository.findAll();
    }

    @GetMapping("/player/{playerId}")
    public List<Progreso> getProgressByPlayer(@PathVariable Integer playerId) {
        return repository.findByPlayerId(playerId);
    }

    // Registra progreso comunicando los 3 microservicios entre sí
    @PostMapping
    public ResponseEntity<?> registrarProgreso(@RequestBody Progreso request) {
        try {
            // 1. Consulta a ms-jugadores si existe el jugador
            Map<String, Object> jugador = jugadorClient.getPlayerById(request.getPlayerId());
            if (jugador == null) return ResponseEntity.badRequest().body("Jugador no encontrado");

            // 2. Consulta a ms-contenido si existe el punto QR
            Map<String, Object> punto = contenidoClient.getPointById(request.getPointId());
            if (punto == null) return ResponseEntity.badRequest().body("Punto QR no encontrado");

            // 3. Guarda el registro en db_progreso
            int puntos = request.getPuntosGanados() > 0 ? request.getPuntosGanados() : 100;
            request.setPuntosGanados(puntos);
            Progreso guardado = repository.save(request);

            // 4. Actualiza puntos y qrCount en ms-jugadores
            jugadorClient.sumarProgreso(request.getPlayerId(), puntos);

            return ResponseEntity.ok(guardado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error comunicando microservicios: " + e.getMessage());
        }
    }
}