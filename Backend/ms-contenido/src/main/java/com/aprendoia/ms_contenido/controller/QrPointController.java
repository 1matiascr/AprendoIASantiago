package com.aprendoia.ms_contenido.controller;

import com.aprendoia.ms_contenido.model.QrPoint;
import com.aprendoia.ms_contenido.repository.QrPointRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/points")
public class QrPointController {

    @Autowired
    private QrPointRepository repository;

    @GetMapping
    public List<QrPoint> getPoints() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<QrPoint> getPointById(@PathVariable Integer id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<QrPoint> createPoint(@RequestBody QrPoint point) {
        if (point.getId() != null && point.getId() == 0) point.setId(null);
        return ResponseEntity.ok(repository.save(point));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QrPoint> updatePoint(@PathVariable Integer id, @RequestBody QrPoint point) {
        return repository.findById(id).map(existing -> {
            existing.setName(point.getName());
            existing.setDescription(point.getDescription());
            existing.setLatitude(point.getLatitude());
            existing.setLongitude(point.getLongitude());
            existing.setCompleted(point.isCompleted());
            existing.setDistanceMeters(point.getDistanceMeters());
            existing.setImageUrl(point.getImageUrl());
            return ResponseEntity.ok(repository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePoint(@PathVariable Integer id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}