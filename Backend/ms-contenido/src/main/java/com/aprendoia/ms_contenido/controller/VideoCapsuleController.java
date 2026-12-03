package com.aprendoia.ms_contenido.controller;

import com.aprendoia.ms_contenido.model.VideoCapsule;
import com.aprendoia.ms_contenido.repository.VideoCapsuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoCapsuleController {

    @Autowired
    private VideoCapsuleRepository repository;

    @GetMapping
    public List<VideoCapsule> getAllVideos() {
        return repository.findAll();
    }

    @GetMapping("/point/{pointId}")
    public List<VideoCapsule> getVideosByPoint(@PathVariable int pointId) {
        return repository.findByPointId(pointId);
    }

    @PostMapping
    public ResponseEntity<VideoCapsule> createVideo(@RequestBody VideoCapsule video) {
        if (video.getId() != null && video.getId() == 0) video.setId(null);
        return ResponseEntity.ok(repository.save(video));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVideo(@PathVariable Integer id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}