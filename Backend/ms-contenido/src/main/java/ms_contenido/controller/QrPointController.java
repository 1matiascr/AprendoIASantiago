package ms_contenido.controller;

import ms_contenido.model.QrPoint;
import ms_contenido.repository.QrPointRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points")
@CrossOrigin(origins = "*")
public class QrPointController {

    private final QrPointRepository qrPointRepository;

    public QrPointController(QrPointRepository qrPointRepository) {
        this.qrPointRepository = qrPointRepository;
    }

    @GetMapping
    public List<QrPoint> getPoints() {
        return qrPointRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<QrPoint> createPoint(@RequestBody QrPoint point) {
        point.setId(null);
        QrPoint saved = qrPointRepository.save(point);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<QrPoint> updatePoint(@PathVariable Integer id, @RequestBody QrPoint pointDetails) {
        return qrPointRepository.findById(id)
                .map(existing -> {
                    existing.setName(pointDetails.getName());
                    existing.setDescription(pointDetails.getDescription());
                    existing.setLatitude(pointDetails.getLatitude());
                    existing.setLongitude(pointDetails.getLongitude());
                    existing.setIsCompleted(pointDetails.getIsCompleted());
                    existing.setDistanceMeters(pointDetails.getDistanceMeters());
                    existing.setImageUrl(pointDetails.getImageUrl());
                    return ResponseEntity.ok(qrPointRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePoint(@PathVariable Integer id) {
        if (!qrPointRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        qrPointRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}