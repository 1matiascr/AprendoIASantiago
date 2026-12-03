package com.aprendoia.ms_progreso.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "ms-contenido")
public interface ContenidoClient {
    @GetMapping("/api/points/{id}")
    Map<String, Object> getPointById(@PathVariable("id") Integer id);
}