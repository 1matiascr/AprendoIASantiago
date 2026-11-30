package ms_contenido.controller;

import ms_contenido.model.VideoCapsule;
import ms_contenido.repository.VideoCapsuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
@CrossOrigin(origins = "*")
public class VideoCapsuleController {

    private final VideoCapsuleRepository videoCapsuleRepository;

    public VideoCapsuleController(VideoCapsuleRepository videoCapsuleRepository) {
        this.videoCapsuleRepository = videoCapsuleRepository;
    }

    @GetMapping
    public List<VideoCapsule> getAllVideos() {
        return videoCapsuleRepository.findAll();
    }

    @GetMapping("/point/{pointId}")
    public List<VideoCapsule> getVideosByPoint(@PathVariable Integer pointId) {
        return videoCapsuleRepository.findByPointId(pointId);
    }

    @PostMapping
    public ResponseEntity<VideoCapsule> createVideo(@RequestBody VideoCapsule video) {
        video.setId(null);
        VideoCapsule saved = videoCapsuleRepository.save(video);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVideo(@PathVariable Integer id) {
        if (!videoCapsuleRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        videoCapsuleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}