package ms_contenido.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "video_capsules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoCapsule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    @Column(length = 1000)
    private String description;

    private String videoUrl;
    private String creatorName;
    private Integer pointId;
}