package ms_jugadores.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "players")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(unique = true)
    private String alias;

    private String avatar;
    private Integer points = 0;
    private Integer qrCount = 0;
    private String pass;

    @JsonProperty("isAdmin")
    private Boolean isAdmin = false;

    @JsonProperty("isCreator")
    private Boolean isCreator = false;
}