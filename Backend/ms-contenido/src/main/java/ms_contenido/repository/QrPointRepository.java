package ms_contenido.repository;

import ms_contenido.model.QrPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QrPointRepository extends JpaRepository<QrPoint, Integer> {
}