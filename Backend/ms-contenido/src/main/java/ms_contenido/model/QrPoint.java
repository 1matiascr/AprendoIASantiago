package ms_contenido.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "qr_points")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(length = 1000)
    private String description;

    private Double latitude;
    private Double longitude;

    @JsonProperty("isCompleted")
    private Boolean isCompleted = false;

    private Integer distanceMeters = 10;
    private String imageUrl = "";
}