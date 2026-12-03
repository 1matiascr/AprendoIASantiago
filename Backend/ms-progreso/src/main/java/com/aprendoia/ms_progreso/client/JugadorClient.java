package com.aprendoia.ms_progreso.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "ms-jugadores")
public interface JugadorClient {
    @GetMapping("/api/players/{id}")
    Map<String, Object> getPlayerById(@PathVariable("id") Integer id);

    @PutMapping("/api/players/{id}/sumar-progreso")
    Map<String, Object> sumarProgreso(@PathVariable("id") Integer id, @RequestParam("puntos") int puntos);
}