package ms_contenido.repository;

import ms_contenido.model.VideoCapsule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoCapsuleRepository extends JpaRepository<VideoCapsule, Integer> {
    List<VideoCapsule> findByPointId(Integer pointId);
}